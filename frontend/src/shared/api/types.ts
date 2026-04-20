export type UserRole = "ADMIN" | "PROJECT_LEAD" | "EMPLOYEE";

export interface UserResponse {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  role: UserRole;
  createdAt: string;
  active: boolean;
}

export interface UserSummary {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresAt: string;
  user: UserResponse;
}

export type ProjectStatus = "ACTIVE" | "ARCHIVED";

export interface ProjectResponse {
  id: string;
  name: string;
  description: string | null;
  status: ProjectStatus;
  createdAt: string;
  createdBy: UserSummary;
  taskCount: number;
  doneTaskCount: number;
}

export interface CreateProjectRequest {
  name: string;
  description?: string | null;
}

export interface UpdateProjectRequest {
  name: string;
  description?: string | null;
}

export type ProjectRole = "LEAD" | "MEMBER";

export interface ProjectMemberResponse {
  id: string;
  user: UserSummary;
  projectRole: ProjectRole;
}

export interface AddProjectMemberRequest {
  userId: string;
  projectRole: ProjectRole;
}

export type TaskStatus = "OPEN" | "IN_PROGRESS" | "DONE";

export interface TaskResponse {
  id: string;
  projectId: string;
  title: string;
  description: string | null;
  status: TaskStatus;
  assignee: UserSummary | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateTaskRequest {
  title: string;
  description?: string | null;
  assigneeId?: string | null;
}

export interface UpdateTaskRequest {
  title: string;
  description?: string | null;
  assigneeId?: string | null;
}

export interface UpdateTaskStatusRequest {
  status: TaskStatus;
}

export interface CreateUserRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  role: UserRole;
}

export interface UpdateUserRequest {
  firstName: string;
  lastName: string;
  role: UserRole;
  active: boolean;
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: { field: string; message: string }[];
}
