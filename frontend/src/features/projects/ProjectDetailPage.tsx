import { useQuery } from "@tanstack/react-query";
import { useParams, Link } from "react-router-dom";
import { projectsApi } from "@/shared/api/endpoints";
import { Badge } from "@/shared/ui/Badge";
import { useAuth } from "@/features/auth/AuthContext";
import { Button } from "@/shared/ui/Button";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { MembersSection } from "./MembersSection";
import { TasksSection } from "@/features/tasks/TasksSection";
import { extractErrorMessage } from "@/shared/api/client";
import { useState } from "react";
import { formatDateTime } from "@/shared/lib/format";

export function ProjectDetailPage() {
  const { id = "" } = useParams();
  const qc = useQueryClient();
  const { user } = useAuth();
  const [actionError, setActionError] = useState<string | null>(null);

  const projectQuery = useQuery({
    queryKey: ["project", id],
    queryFn: () => projectsApi.get(id),
    enabled: Boolean(id),
  });

  const membersQuery = useQuery({
    queryKey: ["project", id, "members"],
    queryFn: () => projectsApi.listMembers(id),
    enabled: Boolean(id),
  });

  const archiveMutation = useMutation({
    mutationFn: () => projectsApi.archive(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ["project", id] });
      qc.invalidateQueries({ queryKey: ["projects"] });
    },
    onError: (err) => setActionError(extractErrorMessage(err)),
  });

  if (projectQuery.isLoading) {
    return <p className="text-sm text-slate-500">Lade Projekt…</p>;
  }
  if (projectQuery.isError || !projectQuery.data) {
    return (
      <div className="rounded-lg bg-red-50 p-4 text-sm text-red-700">
        Projekt konnte nicht geladen werden.
        <div className="mt-2">
          <Link to="/projects" className="text-brand-600 underline">
            Zurück zur Liste
          </Link>
        </div>
      </div>
    );
  }

  const project = projectQuery.data;
  const userId = user?.id;
  const isAdmin = user?.role === "ADMIN";
  const isLead =
    isAdmin ||
    Boolean(
      membersQuery.data?.some(
        (m) => m.user.id === userId && m.projectRole === "LEAD",
      ),
    );

  return (
    <div className="space-y-8">
      <div>
        <Link
          to="/projects"
          className="text-xs text-brand-600 hover:underline"
        >
          ← Alle Projekte
        </Link>
        <div className="mt-2 flex flex-wrap items-start justify-between gap-3">
          <div>
            <div className="mb-1 flex items-center gap-2">
              <h1 className="text-2xl font-semibold">{project.name}</h1>
              <Badge tone={project.status === "ACTIVE" ? "green" : "slate"}>
                {project.status === "ACTIVE" ? "Aktiv" : "Archiviert"}
              </Badge>
            </div>
            <p className="text-sm text-slate-600">
              {project.description ?? "—"}
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Erstellt am {formatDateTime(project.createdAt)} von{" "}
              {project.createdBy.firstName} {project.createdBy.lastName}
            </p>
          </div>
          {isLead && project.status === "ACTIVE" && (
            <Button
              variant="secondary"
              onClick={() => {
                setActionError(null);
                archiveMutation.mutate();
              }}
              disabled={archiveMutation.isPending}
            >
              {archiveMutation.isPending ? "Archiviere…" : "Archivieren"}
            </Button>
          )}
        </div>
        {actionError && (
          <div className="mt-3 rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">
            {actionError}
          </div>
        )}
      </div>

      <TasksSection
        projectId={id}
        members={membersQuery.data ?? []}
        canDelete={isLead}
        readOnly={project.status === "ARCHIVED"}
      />

      <MembersSection
        projectId={id}
        members={membersQuery.data ?? []}
        canManage={isLead && project.status === "ACTIVE"}
      />
    </div>
  );
}
