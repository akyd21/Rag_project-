export default function ChatHeader({ title, onOpenSidebar }) {
  return (
    <header className="topbar">
      <button
        className="mobile-menu"
        onClick={onOpenSidebar}
        aria-label="Open navigation"
      >
        <span /><span /><span />
      </button>
      <div className="breadcrumbs">
        <span>Conversations</span><span className="breadcrumb-divider">/</span>
        <strong>{title}</strong>
      </div>
      <div className="topbar-right">
        <span className="secure-label"><span className="secure-dot" /> PRIVATE SPACE</span>
      </div>
    </header>
  );
}
