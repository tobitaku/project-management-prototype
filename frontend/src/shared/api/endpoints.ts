import { api } from "./client";
import type {
  AddProjectMemberRequest,
  CreateProjectRequest,
  CreateTaskRequest,
  CreateUserRequest,
  LoginRequest,
  LoginResponse,
  ProjectMemberResponse,
  ProjectResponse,
  TaskResponse,
  UpdateProjectRequest,
  UpdateTaskRequest,
  UpdateTaskStatusRequest,
  UpdateUserRequest,
  UserResponse,
} from "./types";

export const authApi = {
  login: (payload: LoginRequest) =>
    api.post<LoginResponse>("/auth/login", payload).then((r) => r.data),
  me: () => api.get<UserResponse>("/auth/me").then((r) => r.data),
  logout: () => api.post("/auth/logout").then(() => undefined),
};

export const projectsApi = {
  list: () => api.get<ProjectResponse[]>("/projects").then((r) => r.data),
  get: (id: string) =>
    api.get<ProjectResponse>(`/projects/${id}`).then((r) => r.data),
  create: (payload: CreateProjectRequest) =>
    api.post<ProjectResponse>("/projects", payload).then((r) => r.data),
  update: (id: string, payload: UpdateProjectRequest) =>
    api.put<ProjectResponse>(`/projects/${id}`, payload).then((r) => r.data),
  archive: (id: string) =>
    api.post<ProjectResponse>(`/projects/${id}/archive`).then((r) => r.data),
  listMembers: (id: string) =>
    api
      .get<ProjectMemberResponse[]>(`/projects/${id}/members`)
      .then((r) => r.data),
  addMember: (id: string, payload: AddProjectMemberRequest) =>
    api
      .post<ProjectMemberResponse>(`/projects/${id}/members`, payload)
      .then((r) => r.data),
  removeMember: (id: string, userId: string) =>
    api.delete(`/projects/${id}/members/${userId}`).then(() => undefined),
};

export const tasksApi = {
  list: (projectId: string) =>
    api
      .get<TaskResponse[]>(`/projects/${projectId}/tasks`)
      .then((r) => r.data),
  create: (projectId: string, payload: CreateTaskRequest) =>
    api
      .post<TaskResponse>(`/projects/${projectId}/tasks`, payload)
      .then((r) => r.data),
  update: (projectId: string, id: string, payload: UpdateTaskRequest) =>
    api
      .put<TaskResponse>(`/projects/${projectId}/tasks/${id}`, payload)
      .then((r) => r.data),
  updateStatus: (
    projectId: string,
    id: string,
    payload: UpdateTaskStatusRequest,
  ) =>
    api
      .patch<TaskResponse>(
        `/projects/${projectId}/tasks/${id}/status`,
        payload,
      )
      .then((r) => r.data),
  remove: (projectId: string, id: string) =>
    api.delete(`/projects/${projectId}/tasks/${id}`).then(() => undefined),
};

export const usersApi = {
  list: () => api.get<UserResponse[]>("/users").then((r) => r.data),
  get: (id: string) => api.get<UserResponse>(`/users/${id}`).then((r) => r.data),
  create: (payload: CreateUserRequest) =>
    api.post<UserResponse>("/users", payload).then((r) => r.data),
  update: (id: string, payload: UpdateUserRequest) =>
    api.put<UserResponse>(`/users/${id}`, payload).then((r) => r.data),
  deactivate: (id: string) => api.delete(`/users/${id}`).then(() => undefined),
};
