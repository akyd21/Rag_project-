import { requestJson } from './apiClient.js';

export function uploadDocument(file, chatId) {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('chatId', chatId);
  return requestJson('/api/upload', { method: 'POST', body: formData });
}
