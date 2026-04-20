import { describe, it, expect, vi, beforeEach } from "vitest";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { LoginPage } from "./LoginPage";
import { AuthProvider } from "./AuthContext";

const loginMock = vi.fn();
const meMock = vi.fn();

vi.mock("@/shared/api/endpoints", () => ({
  authApi: {
    login: (...args: unknown[]) => loginMock(...args),
    me: () => meMock(),
    logout: vi.fn(),
  },
}));

function renderLogin() {
  return render(
    <MemoryRouter initialEntries={["/login"]}>
      <AuthProvider>
        <LoginPage />
      </AuthProvider>
    </MemoryRouter>,
  );
}

describe("LoginPage", () => {
  beforeEach(() => {
    loginMock.mockReset();
    meMock.mockReset();
    meMock.mockRejectedValue(new Error("no token"));
    localStorage.clear();
  });

  it("zeigt Validierungsfehler bei leerem Formular", async () => {
    const user = userEvent.setup();
    renderLogin();
    await user.click(await screen.findByRole("button", { name: /anmelden/i }));
    expect(
      await screen.findByText(/gültige E-Mail/i),
    ).toBeInTheDocument();
  });

  it("ruft Login-API mit eingegebenen Daten auf", async () => {
    loginMock.mockResolvedValue({
      token: "tok",
      tokenType: "Bearer",
      expiresAt: "2026-04-20T12:00:00Z",
      user: {
        id: "1",
        email: "admin@pm.local",
        firstName: "A",
        lastName: "B",
        role: "ADMIN",
        createdAt: "2026-04-20T12:00:00Z",
        active: true,
      },
    });
    const user = userEvent.setup();
    renderLogin();
    await user.type(await screen.findByLabelText(/E-Mail/i), "admin@pm.local");
    await user.type(screen.getByLabelText(/Passwort/i), "admin12345");
    await user.click(screen.getByRole("button", { name: /anmelden/i }));
    await waitFor(() =>
      expect(loginMock).toHaveBeenCalledWith({
        email: "admin@pm.local",
        password: "admin12345",
      }),
    );
  });
});
