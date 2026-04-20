package com.iufallstudie.pm.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.iufallstudie.pm.project.domain.Project;
import com.iufallstudie.pm.project.domain.ProjectMember;
import com.iufallstudie.pm.project.domain.ProjectMemberRepository;
import com.iufallstudie.pm.project.domain.ProjectRepository;
import com.iufallstudie.pm.project.domain.ProjectRole;
import com.iufallstudie.pm.project.domain.ProjectStatus;
import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.domain.UserRepository;
import com.iufallstudie.pm.user.domain.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ApiIntegrationTest {

    @Container
    @SuppressWarnings("resource")
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private ProjectMemberRepository memberRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private User admin;
    private User lead;
    private User employee;
    private User foreignEmployee;
    private Project leadProject;

    @BeforeEach
    void seed() {
        memberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        admin = persistUser("admin@example.com", UserRole.ADMIN);
        lead = persistUser("lead@example.com", UserRole.PROJECT_LEAD);
        employee = persistUser("emp@example.com", UserRole.EMPLOYEE);
        foreignEmployee = persistUser("foreign@example.com", UserRole.EMPLOYEE);

        leadProject = new Project();
        leadProject.setId(UUID.randomUUID());
        leadProject.setName("Seed Projekt");
        leadProject.setDescription("Vorhanden vor Testlauf");
        leadProject.setStatus(ProjectStatus.ACTIVE);
        leadProject.setCreatedAt(Instant.now());
        leadProject.setCreatedBy(lead);
        projectRepository.save(leadProject);

        ProjectMember leadMember = new ProjectMember();
        leadMember.setId(UUID.randomUUID());
        leadMember.setProject(leadProject);
        leadMember.setUser(lead);
        leadMember.setProjectRole(ProjectRole.LEAD);
        memberRepository.save(leadMember);

        ProjectMember empMember = new ProjectMember();
        empMember.setId(UUID.randomUUID());
        empMember.setProject(leadProject);
        empMember.setUser(employee);
        empMember.setProjectRole(ProjectRole.MEMBER);
        memberRepository.save(empMember);
    }

    private User persistUser(String email, UserRole role) {
        User u = new User();
        u.setId(UUID.randomUUID());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode("password123"));
        u.setFirstName("First");
        u.setLastName("Last");
        u.setRole(role);
        u.setCreatedAt(Instant.now());
        u.setActive(true);
        return userRepository.save(u);
    }

    private String login(String email) throws Exception {
        String body = """
                {"email":"%s","password":"password123"}
                """.formatted(email);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void loginFlow_issuesTokenAndGrantsAccessToMe() throws Exception {
        String token = login("admin@example.com");
        assertThat(token).isNotBlank();

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createProject_succeedsForLeadWithValidPayload() throws Exception {
        String token = login("lead@example.com");
        String body = """
                {"name":"Neues Projekt","description":"Demo"}
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Neues Projekt"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createProject_returns400WhenNameMissing() throws Exception {
        String token = login("lead@example.com");
        String body = """
                {"name":"","description":"leer"}
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void createProject_returns403ForEmployee() throws Exception {
        String token = login("emp@example.com");
        String body = """
                {"name":"Darf-nicht","description":null}
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void foreignEmployee_receives403OnOtherProject() throws Exception {
        String token = login("foreign@example.com");

        mockMvc.perform(get("/api/v1/projects/" + leadProject.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
