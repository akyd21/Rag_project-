import { useRef, useState } from 'react';

export default function ChatComposer({
  activeChat,
  isSending,
  isUploading,
  uploadStatus,
  onSend,
  onUpload,
  onDismissUploadStatus
}) {
  const [question, setQuestion] = useState('');
  const fileInputRef = useRef(null);

  function submitQuestion(event) {
    event.preventDefault();
    const text = question.trim();
    if (!text || isSending) return;
    setQuestion('');
    onSend(text);
  }

  async function handleFileChange(event) {
    const file = event.target.files?.[0];
    event.target.value = '';
    await onUpload(file);
  }

  return (
    <footer className="composer-area">
      {uploadStatus && (
        <div className="upload-status" role="status">
          <span className="status-dot" />{uploadStatus}
          <button onClick={onDismissUploadStatus} aria-label="Dismiss upload status">×</button>
        </div>
      )}
      <form className="composer" onSubmit={submitQuestion}>
        <textarea
          value={question}
          onChange={(event) => setQuestion(event.target.value)}
          onKeyDown={(event) => {
            if (event.key === 'Enter' && !event.shiftKey) {
              event.preventDefault();
              event.currentTarget.form.requestSubmit();
            }
          }}
          placeholder="Ask a question about your documents…"
          rows="1"
          aria-label="Your question"
        />
        <div className="composer-actions">
          <div className="composer-left">
            <input
              ref={fileInputRef}
              className="visually-hidden"
              type="file"
              accept="application/pdf,.pdf"
              onChange={handleFileChange}
              aria-label="Choose a PDF to upload"
            />
            <button
              className="attach-button"
              type="button"
              onClick={() => fileInputRef.current?.click()}
              disabled={isUploading}
              title="Upload PDF"
            >
              <span aria-hidden="true">＋</span>
              <span>{isUploading ? 'Adding PDF…' : 'Add a PDF'}</span>
            </button>
            {activeChat && <span className="chat-context">This conversation</span>}
          </div>
          <button
            className="send-button"
            type="submit"
            disabled={!question.trim() || isSending}
            aria-label="Send question"
          >
            {isSending ? <span className="send-spinner" /> : <span aria-hidden="true">↑</span>}
          </button>
        </div>
      </form>
      <p className="composer-hint">Pagewise can make mistakes. Check important details against the source.</p>
    </footer>
  );
}
