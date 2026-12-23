import axios from 'axios';

const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  headers: { 'Content-Type': 'application/json' },
});

export const uploadDocument = async (title, content) =>
  (await client.post('/documents', { title, content })).data;

export const summarize = async (documentId) =>
  (await client.post(`/documents/summary/${documentId}`)).data;

export const ask = async (documentId, question) =>
  (await client.post(`/chats/${documentId}`, { question })).data;

export const fetchChat = async (documentId) =>
  (await client.get(`/chats/${documentId}`)).data;

export const ragAsk = async (documentId, question) =>
  (await client.post(`/rag/${documentId}`, { question })).data;

export const generateText = async (settings) =>
  (await client.post('/generate', settings)).data;

export const runLab = async (request) =>
  (await client.post('/lab', request)).data;

export const fetchEvaly = async () =>
  (await client.get('/evaly')).data;

export const saveJournal = async (reflection) =>
  (await client.post('/journal', { reflection })).data;

export const fetchJournal = async () =>
  (await client.get('/journal')).data;

export function getErrorMessage(error) {
  return error?.response?.data?.message || error?.message || 'Something went wrong.';
}
