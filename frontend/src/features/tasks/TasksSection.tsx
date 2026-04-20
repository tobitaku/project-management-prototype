import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { tasksApi } from "@/shared/api/endpoints";
import { Button } from "@/shared/ui/Button";
import { Modal } from "@/shared/ui/Modal";
import { Badge } from "@/shared/ui/Badge";
import { extractErrorMessage } from "@/shared/api/client";
import type {
  ProjectMemberResponse,
  TaskStatus,
} from "@/shared/api/types";

const taskSchema = z.object({
  title: z.string().min(1, "Titel ist erforderlich").max(200),
  description: z.string().max(4000).optional(),
  assigneeId: z.string().optional(),
});

type TaskForm = z.infer<typeof taskSchema>;

interface Props {
  projectId: string;
  members: ProjectMemberResponse[];
  canDelete: boolean;
  readOnly: boolean;
}

const statusTone: Record<TaskStatus, "slate" | "amber" | "green"> = {
  OPEN: "slate",
  IN_PROGRESS: "amber",
  DONE: "green",
};

const statusLabel: Record<TaskStatus, string> = {
  OPEN: "Offen",
  IN_PROGRESS: "In Arbeit",
  DONE: "Erledigt",
};

export function TasksSection({ projectId, members, canDelete, readOnly }: Props) {
  const qc = useQueryClient();
  const [open, setOpen] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const tasksQuery = useQuery({
    queryKey: ["project", projectId, "tasks"],
    queryFn: () => tasksApi.list(projectId),
  });

  const createMutation = useMutation({
    mutationFn: (values: TaskForm) =>
      tasksApi.create(projectId, {
        title: values.title,
        description: values.description || null,
        assigneeId: values.assigneeId || null,
      }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["project", projectId, "tasks"] });
      qc.invalidateQueries({ queryKey: ["project", projectId] });
      setOpen(false);
      form.reset();
      setError(null);
    },
    onError: (err) => setError(extractErrorMessage(err)),
  });

  const statusMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: TaskStatus }) =>
      tasksApi.updateStatus(projectId, id, { status }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["project", projectId, "tasks"] });
      qc.invalidateQueries({ queryKey: ["project", projectId] });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => tasksApi.remove(projectId, id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["project", projectId, "tasks"] });
      qc.invalidateQueries({ queryKey: ["project", projectId] });
    },
  });

  const form = useForm<TaskForm>({
    resolver: zodResolver(taskSchema),
    defaultValues: { title: "", description: "", assigneeId: "" },
  });

  return (
    <section>
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-lg font-semibold">Aufgaben</h2>
        {!readOnly && (
          <Button
            onClick={() => {
              setError(null);
              setOpen(true);
            }}
          >
            Neue Aufgabe
          </Button>
        )}
      </div>

      <div className="overflow-hidden rounded-lg bg-white shadow-sm ring-1 ring-slate-200">
        <table className="min-w-full divide-y divide-slate-200 text-sm">
          <thead className="bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500">
            <tr>
              <th className="px-4 py-2">Titel</th>
              <th className="px-4 py-2">Status</th>
              <th className="px-4 py-2">Zuständig</th>
              <th className="px-4 py-2" />
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {tasksQuery.isLoading && (
              <tr>
                <td colSpan={4} className="px-4 py-6 text-center text-slate-500">
                  Lade Aufgaben…
                </td>
              </tr>
            )}
            {tasksQuery.data?.length === 0 && (
              <tr>
                <td colSpan={4} className="px-4 py-6 text-center text-slate-500">
                  Noch keine Aufgaben.
                </td>
              </tr>
            )}
            {tasksQuery.data?.map((t) => (
              <tr key={t.id}>
                <td className="px-4 py-2">
                  <div className="font-medium text-slate-800">{t.title}</div>
                  {t.description && (
                    <div className="text-xs text-slate-500 line-clamp-1">
                      {t.description}
                    </div>
                  )}
                </td>
                <td className="px-4 py-2">
                  {readOnly ? (
                    <Badge tone={statusTone[t.status]}>
                      {statusLabel[t.status]}
                    </Badge>
                  ) : (
                    <select
                      className="rounded-md border border-slate-300 px-2 py-1 text-xs"
                      value={t.status}
                      disabled={statusMutation.isPending}
                      onChange={(e) =>
                        statusMutation.mutate({
                          id: t.id,
                          status: e.target.value as TaskStatus,
                        })
                      }
                    >
                      <option value="OPEN">Offen</option>
                      <option value="IN_PROGRESS">In Arbeit</option>
                      <option value="DONE">Erledigt</option>
                    </select>
                  )}
                </td>
                <td className="px-4 py-2 text-slate-600">
                  {t.assignee
                    ? `${t.assignee.firstName} ${t.assignee.lastName}`
                    : "—"}
                </td>
                <td className="px-4 py-2 text-right">
                  {canDelete && !readOnly && (
                    <Button
                      variant="ghost"
                      onClick={() => deleteMutation.mutate(t.id)}
                      disabled={deleteMutation.isPending}
                    >
                      Löschen
                    </Button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <Modal open={open} onClose={() => setOpen(false)} title="Aufgabe anlegen">
        <form
          onSubmit={form.handleSubmit((v) => createMutation.mutate(v))}
          className="space-y-4"
          noValidate
        >
          <div>
            <label className="mb-1 block text-sm font-medium">Titel</label>
            <input
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("title")}
            />
            {form.formState.errors.title && (
              <p className="mt-1 text-xs text-red-600">
                {form.formState.errors.title.message}
              </p>
            )}
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">
              Beschreibung
            </label>
            <textarea
              rows={3}
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("description")}
            />
          </div>
          <div>
            <label className="mb-1 block text-sm font-medium">
              Zuständig (optional)
            </label>
            <select
              className="w-full rounded-md border border-slate-300 px-3 py-2 text-sm"
              {...form.register("assigneeId")}
            >
              <option value="">— niemand —</option>
              {members.map((m) => (
                <option key={m.user.id} value={m.user.id}>
                  {m.user.firstName} {m.user.lastName}
                </option>
              ))}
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
              {createMutation.isPending ? "Speichern…" : "Anlegen"}
            </Button>
          </div>
        </form>
      </Modal>
    </section>
  );
}
