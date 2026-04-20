import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useMemo, useState } from "react";
import { projectsApi, usersApi } from "@/shared/api/endpoints";
import { Badge } from "@/shared/ui/Badge";
import { Button } from "@/shared/ui/Button";
import type {
  ProjectMemberResponse,
  ProjectRole,
} from "@/shared/api/types";
import { extractErrorMessage } from "@/shared/api/client";
import { useAuth } from "@/features/auth/AuthContext";

interface Props {
  projectId: string;
  members: ProjectMemberResponse[];
  canManage: boolean;
}

export function MembersSection({ projectId, members, canManage }: Props) {
  const qc = useQueryClient();
  const { user } = useAuth();
  const [userIdToAdd, setUserIdToAdd] = useState("");
  const [role, setRole] = useState<ProjectRole>("MEMBER");
  const [error, setError] = useState<string | null>(null);

  const usersQuery = useQuery({
    queryKey: ["users"],
    queryFn: usersApi.list,
    enabled: canManage && user?.role === "ADMIN",
  });

  const addMutation = useMutation({
    mutationFn: () =>
      projectsApi.addMember(projectId, { userId: userIdToAdd, projectRole: role }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["project", projectId, "members"] });
      qc.invalidateQueries({ queryKey: ["project", projectId] });
      setUserIdToAdd("");
      setError(null);
    },
    onError: (err) => setError(extractErrorMessage(err)),
  });

  const removeMutation = useMutation({
    mutationFn: (memberUserId: string) =>
      projectsApi.removeMember(projectId, memberUserId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["project", projectId, "members"] });
      qc.invalidateQueries({ queryKey: ["project", projectId] });
    },
    onError: (err) => setError(extractErrorMessage(err)),
  });

  const availableUsers = useMemo(() => {
    if (!usersQuery.data) return [];
    const memberIds = new Set(members.map((m) => m.user.id));
    return usersQuery.data.filter((u) => u.active && !memberIds.has(u.id));
  }, [usersQuery.data, members]);

  return (
    <section>
      <h2 className="mb-3 text-lg font-semibold">Mitglieder</h2>

      <div className="overflow-hidden rounded-lg bg-white shadow-sm ring-1 ring-slate-200">
        <table className="min-w-full divide-y divide-slate-200 text-sm">
          <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500">
            <tr>
              <th className="px-4 py-2">Name</th>
              <th className="px-4 py-2">E-Mail</th>
              <th className="px-4 py-2">Rolle im Projekt</th>
              <th className="px-4 py-2" />
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {members.length === 0 && (
              <tr>
                <td
                  colSpan={4}
                  className="px-4 py-6 text-center text-slate-500"
                >
                  Noch keine Mitglieder.
                </td>
              </tr>
            )}
            {members.map((m) => (
              <tr key={m.id}>
                <td className="px-4 py-2 font-medium text-slate-800">
                  {m.user.firstName} {m.user.lastName}
                </td>
                <td className="px-4 py-2 text-slate-600">{m.user.email}</td>
                <td className="px-4 py-2">
                  <Badge tone={m.projectRole === "LEAD" ? "violet" : "blue"}>
                    {m.projectRole === "LEAD" ? "Leitung" : "Mitglied"}
                  </Badge>
                </td>
                <td className="px-4 py-2 text-right">
                  {canManage && m.projectRole !== "LEAD" && (
                    <Button
                      variant="ghost"
                      onClick={() => removeMutation.mutate(m.user.id)}
                      disabled={removeMutation.isPending}
                    >
                      Entfernen
                    </Button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {canManage && (
        <div className="mt-4 rounded-lg bg-white p-4 shadow-sm ring-1 ring-slate-200">
          <h3 className="mb-3 text-sm font-medium">Mitglied hinzufügen</h3>
          {user?.role === "ADMIN" ? (
            <div className="flex flex-wrap items-end gap-3">
              <div className="flex-1 min-w-[220px]">
                <label className="mb-1 block text-xs font-medium text-slate-600">
                  Nutzer
                </label>
                <select
                  className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
                  value={userIdToAdd}
                  onChange={(e) => setUserIdToAdd(e.target.value)}
                >
                  <option value="">Bitte wählen…</option>
                  {availableUsers.map((u) => (
                    <option key={u.id} value={u.id}>
                      {u.firstName} {u.lastName} — {u.email}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="mb-1 block text-xs font-medium text-slate-600">
                  Rolle
                </label>
                <select
                  className="rounded-md border border-slate-300 px-3 py-2 text-sm"
                  value={role}
                  onChange={(e) => setRole(e.target.value as ProjectRole)}
                >
                  <option value="MEMBER">Mitglied</option>
                  <option value="LEAD">Leitung</option>
                </select>
              </div>
              <Button
                onClick={() => addMutation.mutate()}
                disabled={!userIdToAdd || addMutation.isPending}
              >
                Hinzufügen
              </Button>
            </div>
          ) : (
            <div className="space-y-2">
              <p className="text-xs text-slate-500">
                Füge per User-ID hinzu (nur Admins dürfen die Nutzerliste
                abrufen).
              </p>
              <div className="flex flex-wrap items-end gap-3">
                <input
                  className="flex-1 min-w-[220px] rounded-md border border-slate-300 px-3 py-2 text-sm"
                  placeholder="User-UUID"
                  value={userIdToAdd}
                  onChange={(e) => setUserIdToAdd(e.target.value)}
                />
                <select
                  className="rounded-md border border-slate-300 px-3 py-2 text-sm"
                  value={role}
                  onChange={(e) => setRole(e.target.value as ProjectRole)}
                >
                  <option value="MEMBER">Mitglied</option>
                  <option value="LEAD">Leitung</option>
                </select>
                <Button
                  onClick={() => addMutation.mutate()}
                  disabled={!userIdToAdd || addMutation.isPending}
                >
                  Hinzufügen
                </Button>
              </div>
            </div>
          )}
          {error && (
            <div className="mt-3 rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">
              {error}
            </div>
          )}
        </div>
      )}
    </section>
  );
}
