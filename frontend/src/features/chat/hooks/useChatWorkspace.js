import { useCallback, useEffect, useState } from 'react';
import { getCurrentUser, logout } from '../../../services/authApi.js';
import { askQuestion, createChat, listChats, listMessages } from '../../../services/chatApi.js';
import { uploadDocument } from '../../../services/documentApi.js';

export default function useChatWorkspace() {
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(true);
  const [chats, setChats] = useState([]);
  const [activeChat, setActiveChat] = useState(null);
  const [messages, setMessages] = useState([]);
  const [isSending, setIsSending] = useState(false);
  const [isUploading, setIsUploading] = useState(false);
  const [uploadStatus, setUploadStatus] = useState('');
  const [pageError, setPageError] = useState('');
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const loadChat = useCallback(async (chat) => {
    setActiveChat(chat);
    setMessages([]);
    setUploadStatus('');
    setPageError('');
    setSidebarOpen(false);
    try {
      setMessages(await listMessages(chat.id));
    } catch (error) {
      setPageError(`Could not load this chat: ${error.message}`);
    }
  }, []);

  const startChat = useCallback(async () => {
    const chat = await createChat();
    setChats((current) => [chat, ...current.filter((item) => item.id !== chat.id)]);
    setActiveChat(chat);
    setMessages([]);
    setUploadStatus('');
    setPageError('');
    setSidebarOpen(false);
    return chat;
  }, []);

  const refreshChats = useCallback(async () => {
    const latestChats = await listChats();
    setChats(latestChats);
    return latestChats;
  }, []);

  useEffect(() => {
    let active = true;

    async function initialize() {
      try {
        const profile = await getCurrentUser();
        if (!active) return;
        setUser(profile);
        const latestChats = await refreshChats();
        if (!active) return;
        if (latestChats.length) {
          await loadChat(latestChats[0]);
        } else {
          await startChat();
        }
      } catch (error) {
        if (!active) return;
        if (error.status !== 401) {
          setPageError(`Could not connect to the app: ${error.message}`);
        }
      } finally {
        if (active) setIsLoading(false);
      }
    }

    initialize();
    return () => {
      active = false;
    };
  }, [loadChat, refreshChats, startChat]);

  const sendQuestion = useCallback(async (question) => {
    const text = question.trim();
    if (!text || isSending) return;

    setIsSending(true);
    setPageError('');
    let chat = activeChat;
    let pendingId = null;
    try {
      if (!chat) chat = await startChat();
      pendingId = `pending-${Date.now()}`;
      setMessages((current) => [
        ...current,
        { id: pendingId, role: 'user', content: text, sources: [] },
        { id: `${pendingId}-answer`, role: 'assistant', content: 'Thinking...', sources: [] }
      ]);

      const answer = await askQuestion(chat.id, text);
      setMessages((current) => current.map((message) =>
        message.id === `${pendingId}-answer`
          ? { ...message, content: answer.answer, sources: answer.sources || [] }
          : message
      ));

      const latestChats = await refreshChats();
      const updatedChat = latestChats.find((item) => item.id === chat.id);
      if (updatedChat) setActiveChat(updatedChat);
    } catch (error) {
      setPageError(`Could not send your question: ${error.message}`);
      if (pendingId) {
        setMessages((current) => current.map((message) =>
          message.id === `${pendingId}-answer`
            ? { ...message, content: 'I could not get an answer this time. Please try again.' }
            : message
        ));
      }
    } finally {
      setIsSending(false);
    }
  }, [activeChat, isSending, refreshChats, startChat]);

  const uploadPdf = useCallback(async (file) => {
    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.pdf')) {
      setUploadStatus('Choose a PDF file to upload.');
      return;
    }
    if (file.size > 20 * 1024 * 1024) {
      setUploadStatus('This PDF is larger than the 20 MB upload limit.');
      return;
    }

    setIsUploading(true);
    setUploadStatus('Uploading and preparing your PDF…');
    setPageError('');
    try {
      const chat = activeChat || await startChat();
      const result = await uploadDocument(file, chat.id);
      setUploadStatus(`${result.file} is ready — ${result.chunks} sections indexed.`);
    } catch (error) {
      setUploadStatus(`Upload failed: ${error.message}`);
    } finally {
      setIsUploading(false);
    }
  }, [activeChat, startChat]);

  const signOut = useCallback(async () => {
    try {
      await logout();
      setUser(null);
      setChats([]);
      setActiveChat(null);
      setMessages([]);
    } catch (error) {
      setPageError(`Could not sign out: ${error.message}`);
    }
  }, []);

  return {
    user,
    isLoading,
    chats,
    activeChat,
    messages,
    isSending,
    isUploading,
    uploadStatus,
    pageError,
    sidebarOpen,
    setSidebarOpen,
    setUploadStatus,
    setPageError,
    loadChat,
    startChat,
    sendQuestion,
    uploadPdf,
    signOut
  };
}
