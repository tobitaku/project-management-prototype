import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { Link } from "react-router-dom";
import { projectsApi } from "@/shared/api/endpoints";
import { Button } from "@/shared/ui/Button";
import { Modal } from "@/shared/ui/Modal";
import { Badge } from "@/shared/ui/Badge";
import { extractErrorMessage } from "@/shared/api/client";
import { useAuth } from "@/features/auth/AuthContext";
import { formatDate } from "@/shared/lib/format";

const createSchema = z.object({
  name: z.string().min(1, "Name ist erforderlich").max(200),
  description: z.string().max(2000).optional(),
});

type CreateForm = z.infer<typeof createSchema>;

export function ProjectsListPage() {
  const { user } = useAuth();
  const [open, setOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const qc = useQueryClient();

  const { data: projects, isLoading } = useQuery({
    queryKey: ["projects"],
    queryFn: projectsApi.list,
  });

  const createMutation = useMutation({
    mutationFn: (payload: CreateForm) => projectsApi.create(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["projects"] });
      setOpen(false);
      form.reset();
    },
    onError: (err) => setError(extractErrorMessage(err)),
  });

  const form = useForm<CreateForm>({
    resolver: zodResolver(createSchema),
    defaultValues: { name: "", description: "" },
  });

  const canCreate = user?.role === "ADMIN" || user?.role === "PROJECT_LEAD";

  return (
    <div>
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-semibold">Projekte</h1>
          <p className="text-sm text-slate-500">
            Projekte, in denen du Mitglied bist.
          </p>
        </div>
        {canCreate && (
          <Button
            onClick={() => {
              setError(null);
              setOpen(true);
            }}
          >
            Neues Projekt
          </Button>
        )}
      </div>

      {isLoading ? (
        <p className="text-sm text-slate-500">Lade Projekte…</p>
      ) : projects && projects.length > 0 ? (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
          {projects.map((p) => (
            <Link
              key={p.id}
              to={`/projects/${p.id}`}
              className="group rounded-xl bg-white p-5 shadow-sm ring-1 ring-slate-200 transition hover:shadow-md"
            >
              <div className="mb-2 flex items-start justify-between gap-2">
                <h2 className="text-base font-semibold text-slate-900 group-hover:text-brand-600">
                  {p.name}
                </h2>
                <Badge tone={p.status === "ACTIVE" ? "green" : "slate"}>
                  {p.status === "ACTIVE" ? "Aktiv" : "Archiviert"}
                </Badge>
              </div>
              <p className="mb-4 line-clamp-2 text-sm text-slate-600">
                {p.description ?? "—"}
              </p>
              <dl className="grid grid-cols-3 gap-2 text-xs text-slate-500">
                <div>
                  <dt>Aufgaben</dt>
                  <dd className="text-sm font-medium text-slate-800">
                    {p.taskCount}
                  </dd>
                </div>
                <div>
                  <dt>Erledigt</dt>
                  <dd className="text-sm font-medium text-slate-800">
                    {p.doneTaskCount}
                  </dd>
                </div>
                <div>
                  <dt>Erstellt</dt>
                  <dd className="text-sm font-medium text-slate-800">
                    {formatDate(p.createdAt)}
                  </dd>
                </div>
              </dl>
            </Link>
          ))}
        </div>
      ) : (
        <div className="rounded-lg border border-dashed border-slate-300 bg-white p-10 text-center">
          <p className="text-sm text-slate-600">
            Noch keine Projekte. {canCreate ? "Lege eines an." : ""}
          </p>
        </div>
      )}

      <Modal open={open} onClose={() => setOpen(false)} title="Projekt anlegen">
        <form
          onSubmit={form.handleSubmit((v) => createMutation.mutate(v))}
          className="space-y-4"
          noValidate
        >
          <div>
            <label htmlFor="project-name" className="mb-1 block text-sm font-medium">
              Name
            </label>
            <input
              id="project-name"
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("name")}
            />
            {form.formState.errors.name && (
              <p className="mt-1 text-xs text-red-600">
                {form.formState.errors.name.message}
              </p>
            )}
          </div>
          <div>
            <label
              htmlFor="project-description"
              className="mb-1 block text-sm font-medium"
            >
              Beschreibung
            </label>
            <textarea
              id="project-description"
              rows={3}
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("description")}
            />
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
              {createMutation.isPending ? "Speichern…" : "Anlegen"}
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
