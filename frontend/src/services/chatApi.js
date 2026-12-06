import { requestJson } from './apiClient.js';

export function listChats() {
  return requestJson('/api/chats');
}

export function createChat() {
  return requestJson('/api/chats', { method: 'POST' });
}

export function listMessages(chatId) {
  return requestJson(`/api/chats/${encodeURIComponent(chatId)}/messages`);
}

export function askQuestion(chatId, question) {
  return requestJson('/api/ask', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ chatId, question })
  });
}
