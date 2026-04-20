import axios, { AxiosError } from "axios";
import type { ApiError } from "./types";
import { tokenStorage } from "./tokenStorage";

export const api = axios.create({
  baseURL: "/api/v1",
  headers: { "Content-Type": "application/json" },
});

api.interceptors.request.use((config) => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

let unauthorizedHandler: (() => void) | null = null;

export function setUnauthorizedHandler(handler: () => void): void {
  unauthorizedHandler = handler;
}

api.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiError>) => {
    if (error.response?.status === 401) {
      tokenStorage.clear();
      unauthorizedHandler?.();
    }
    return Promise.reject(error);
  },
);

export function extractErrorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiError>(error) && error.response?.data) {
    const body = error.response.data;
    if (body.fieldErrors?.length) {
      return body.fieldErrors.map((f) => `${f.field}: ${f.message}`).join("; ");
    }
    return body.message ?? `HTTP ${body.status}`;
  }
  if (error instanceof Error) return error.message;
  return "Unbekannter Fehler";
}
