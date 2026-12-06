import { useEffect, useRef } from 'react';

function MessageItem({ message }) {
  const isUser = message.role === 'user';
  return (
    <article className={`message-row ${isUser ? 'from-user' : 'from-assistant'}`}>
      {!isUser && <div className="assistant-avatar" aria-hidden="true">P</div>}
      <div className="message-body">
        {!isUser && <span className="message-author">Pagewise</span>}
        <div className={`message-bubble ${isUser ? 'user-bubble' : ''}`}>
          {message.content}
        </div>
        {message.sources?.length > 0 && (
          <div className="source-list">
            <span className="source-label">SOURCES</span>
            {message.sources.map((source) => (
              <span className="source-chip" key={source}>
                <span aria-hidden="true">▤</span> {source}
              </span>
            ))}
          </div>
        )}
      </div>
    </article>
  );
}

export default function MessageList({ messages }) {
  const endRef = useRef(null);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth', block: 'end' });
  }, [messages]);

  return (
    <div className="message-list">
      {messages.map((message) => <MessageItem key={message.id} message={message} />)}
      <div ref={endRef} />
    </div>
  );
}
