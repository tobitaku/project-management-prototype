import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { usersApi } from "@/shared/api/endpoints";
import { Button } from "@/shared/ui/Button";
import { Modal } from "@/shared/ui/Modal";
import { Badge } from "@/shared/ui/Badge";
import type { UserRole } from "@/shared/api/types";
import { extractErrorMessage } from "@/shared/api/client";

const userSchema = z.object({
  email: z.string().email("Bitte gültige E-Mail eingeben"),
  password: z.string().min(8, "Mindestens 8 Zeichen"),
  firstName: z.string().min(1, "Erforderlich"),
  lastName: z.string().min(1, "Erforderlich"),
  role: z.enum(["ADMIN", "PROJECT_LEAD", "EMPLOYEE"]),
});

type UserForm = z.infer<typeof userSchema>;

const roleLabel: Record<UserRole, string> = {
  ADMIN: "Administrator",
  PROJECT_LEAD: "Projektleitung",
  EMPLOYEE: "Mitarbeiter",
};

export function UsersPage() {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const usersQuery = useQuery({
    queryKey: ["users"],
    queryFn: usersApi.list,
  });

  const createMutation = useMutation({
    mutationFn: (values: UserForm) => usersApi.create(values),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["users"] });
      setOpen(false);
      form.reset();
      setError(null);
    },
    onError: (err) => setError(extractErrorMessage(err)),
  });

  const deactivateMutation = useMutation({
    mutationFn: (id: string) => usersApi.deactivate(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: ["users"] }),
  });

  const form = useForm<UserForm>({
    resolver: zodResolver(userSchema),
    defaultValues: {
      email: "",
      password: "",
      firstName: "",
      lastName: "",
      role: "EMPLOYEE",
    },
  });

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-semibold">Nutzerverwaltung</h1>
          <p className="text-sm text-slate-500">
            Nutzer anlegen, Rollen zuweisen, deaktivieren.
          </p>
        </div>
        <Button
          onClick={() => {
            setError(null);
            setOpen(true);
          }}
        >
          Nutzer anlegen
        </Button>
      </div>

      <div className="overflow-hidden rounded-lg bg-white shadow-sm ring-1 ring-slate-200">
        <table className="min-w-full divide-y divide-slate-200 text-sm">
          <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500">
            <tr>
              <th className="px-4 py-2">Name</th>
              <th className="px-4 py-2">E-Mail</th>
              <th className="px-4 py-2">Rolle</th>
              <th className="px-4 py-2">Status</th>
              <th className="px-4 py-2" />
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {usersQuery.isLoading && (
              <tr>
                <td colSpan={5} className="px-4 py-6 text-center text-slate-500">
                  Lade Nutzer…
                </td>
              </tr>
            )}
            {usersQuery.data?.map((u) => (
              <tr key={u.id}>
                <td className="px-4 py-2 font-medium">
                  {u.firstName} {u.lastName}
                </td>
                <td className="px-4 py-2 text-slate-600">{u.email}</td>
                <td className="px-4 py-2">
                  <Badge
                    tone={
                      u.role === "ADMIN"
                        ? "violet"
                        : u.role === "PROJECT_LEAD"
                          ? "blue"
                          : "slate"
                    }
                  >
                    {roleLabel[u.role]}
                  </Badge>
                </td>
                <td className="px-4 py-2">
                  <Badge tone={u.active ? "green" : "red"}>
                    {u.active ? "Aktiv" : "Deaktiviert"}
                  </Badge>
                </td>
                <td className="px-4 py-2 text-right">
                  {u.active && (
                    <Button
                      variant="ghost"
                      onClick={() => deactivateMutation.mutate(u.id)}
                      disabled={deactivateMutation.isPending}
                    >
                      Deaktivieren
                    </Button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <Modal open={open} onClose={() => setOpen(false)} title="Nutzer anlegen">
        <form
          onSubmit={form.handleSubmit((v) => createMutation.mutate(v))}
          className="space-y-4"
          noValidate
        >
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="mb-1 block text-sm font-medium">Vorname</label>
              <input
                className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
                {...form.register("firstName")}
              />
              {form.formState.errors.firstName && (
                <p className="mt-1 text-xs text-red-600">
                  {form.formState.errors.firstName.message}
                </p>
              )}
            </div>
            <div>
              <label className="mb-1 block text-sm font-medium">Nachname</label>
              <input
                className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
                {...form.register("lastName")}
              />
              {form.formState.errors.lastName && (
                <p className="mt-1 text-xs text-red-600">
                  {form.formState.errors.lastName.message}
                </p>
              )}
            </div>
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">E-Mail</label>
            <input
              type="email"
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("email")}
            />
            {form.formState.errors.email && (
              <p className="mt-1 text-xs text-red-600">
                {form.formState.errors.email.message}
              </p>
            )}
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">Passwort</label>
            <input
              type="password"
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("password")}
            />
            {form.formState.errors.password && (
              <p className="mt-1 text-xs text-red-600">
                {form.formState.errors.password.message}
              </p>
            )}
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">Rolle</label>
            <select
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("role")}
            >
              <option value="EMPLOYEE">Mitarbeiter</option>
              <option value="PROJECT_LEAD">Projektleitung</option>
              <option value="ADMIN">Administrator</option>
            </select>
          </div>
          {error && (
            <div className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">
              {error}
            </div>
          )}
          <div className="flex justify-end gap-2">
            <Button
              type="button"
              variant="secondary"
              onClick={() => setOpen(false)}
            >
              Abbrechen
            </Button>
            <Button type="submit" disabled={createMutation.isPending}>
              {createMutation.isPending ? "Anlegen…" : "Anlegen"}
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
