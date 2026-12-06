import BrandMark from '../../../components/BrandMark.jsx';
import { formatDate } from '../../../utils/formatDate.js';

export default function ChatSidebar({
  chats,
  activeChat,
  user,
  onNewChat,
  onSelectChat,
  onLogout,
  onClose
}) {
  return (
    <>
      <button
        className="mobile-backdrop"
        aria-label="Close navigation"
        onClick={onClose}
      />
      <aside className="sidebar">
        <a className="brand" href="/" aria-label="Pagewise home">
          <BrandMark />
          <span>pagewise<span className="brand-period">.</span></span>
        </a>
        <button className="new-chat-button" onClick={onNewChat}>
          <span className="plus-icon" aria-hidden="true">+</span>
          New conversation
          <span className="shortcut">⌘ K</span>
        </button>
        <div className="nav-section-title">
          <span>YOUR LIBRARY</span>
          <span className="chat-count">{chats.length}</span>
        </div>
        <nav className="chat-list" aria-label="Chat history">
          {chats.map((chat) => (
            <button
              className={`chat-item ${activeChat?.id === chat.id ? 'selected' : ''}`}
              key={chat.id}
              onClick={() => onSelectChat(chat)}
              title={chat.title}
            >
              <span className="chat-item-icon" aria-hidden="true">◷</span>
              <span className="chat-item-copy">
                <span className="chat-item-title">{chat.title}</span>
                <span className="chat-item-date">{formatDate(chat.updatedAt)}</span>
              </span>
            </button>
          ))}
          {!chats.length && <p className="no-chats">Your conversations will appear here.</p>}
        </nav>
        <div className="sidebar-bottom">
          <div className="privacy-note">
            <span className="privacy-icon" aria-hidden="true">✦</span>
            <p><strong>Your space, your sources.</strong><br />Your documents are only visible to you.</p>
          </div>
          <div className="account-row">
            <div className="account-avatar" aria-hidden="true">
              {(user.name || user.email || 'U').charAt(0).toUpperCase()}
            </div>
            <div className="account-copy">
              <strong>{user.name || 'Your account'}</strong>
              <span>{user.email}</span>
            </div>
            <button
              className="logout-button"
              onClick={onLogout}
              title="Sign out"
              aria-label="Sign out"
            >
              ↗
            </button>
          </div>
        </div>
      </aside>
    </>
  );
}
