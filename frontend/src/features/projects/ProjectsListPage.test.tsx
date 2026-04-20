import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ProjectsListPage } from "./ProjectsListPage";

const listMock = vi.fn();
const createMock = vi.fn();

vi.mock("@/shared/api/endpoints", () => ({
  projectsApi: {
    list: () => listMock(),
    create: (payload: unknown) => createMock(payload),
  },
  usersApi: { list: vi.fn() },
}));

vi.mock("@/features/auth/AuthContext", () => ({
  useAuth: () => ({
    user: {
      id: "u1",
      email: "lead@example.com",
      firstName: "Lara",
      lastName: "Lead",
      role: "PROJECT_LEAD",
      active: true,
      createdAt: "2026-04-20T12:00:00Z",
    },
    loading: false,
    login: vi.fn(),
    logout: vi.fn(),
  }),
}));

function renderPage() {
  const qc = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return render(
    <MemoryRouter>
      <QueryClientProvider client={qc}>
        <ProjectsListPage />
      </QueryClientProvider>
    </MemoryRouter>,
  );
}

describe("ProjectsListPage", () => {
  beforeEach(() => {
    listMock.mockReset();
    createMock.mockReset();
  });

  it("rendert eine Projektliste", async () => {
    listMock.mockResolvedValue([
      {
        id: "p1",
        name: "Kundenportal",
        description: "Beschreibung",
        status: "ACTIVE",
        createdAt: "2026-04-20T12:00:00Z",
        createdBy: {
          id: "u1",
          email: "lead@example.com",
          firstName: "Lara",
          lastName: "Lead",
        },
        taskCount: 3,
        doneTaskCount: 1,
      },
    ]);
    renderPage();
    expect(await screen.findByText("Kundenportal")).toBeInTheDocument();
    expect(screen.getByText("Aktiv")).toBeInTheDocument();
  });

  it("oeffnet das Anlege-Modal und sendet create", async () => {
    listMock.mockResolvedValue([]);
    createMock.mockResolvedValue({
      id: "p2",
      name: "Neu",
      description: null,
      status: "ACTIVE",
      createdAt: "2026-04-20T12:00:00Z",
      createdBy: {
        id: "u1",
        email: "lead@example.com",
        firstName: "Lara",
        lastName: "Lead",
      },
      taskCount: 0,
      doneTaskCount: 0,
    });
    const user = userEvent.setup();
    renderPage();
    await user.click(await screen.findByRole("button", { name: /neues projekt/i }));
    await user.type(screen.getByLabelText(/name/i), "Neu");
    await user.click(screen.getByRole("button", { name: /^anlegen$/i }));
    await waitFor(() =>
      expect(createMock).toHaveBeenCalledWith({ name: "Neu", description: "" }),
    );
  });
});
