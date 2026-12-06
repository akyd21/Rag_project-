import { requestJson } from './apiClient.js';

export function getCurrentUser() {
  return requestJson('/api/me');
}

export async function logout() {
  const response = await fetch('/logout', {
    method: 'POST',
    credentials: 'same-origin'
  });
  if (!response.ok) {
    throw new Error(`Request failed (${response.status})`);
  }
}
