import BrandMark from '../components/BrandMark.jsx';
import LoginScreen from '../features/auth/components/LoginScreen.jsx';
import ChatComposer from '../features/chat/components/ChatComposer.jsx';
import ChatHeader from '../features/chat/components/ChatHeader.jsx';
import MessageList from '../features/chat/components/MessageList.jsx';
import ChatSidebar from '../features/chat/components/ChatSidebar.jsx';
import WelcomeScreen from '../features/chat/components/WelcomeScreen.jsx';
import useChatWorkspace from '../features/chat/hooks/useChatWorkspace.js';

export default function App() {
  const workspace = useChatWorkspace();

  if (workspace.isLoading) {
    return (
      <main className="loading-screen">
        <BrandMark />
        <span>Opening your library…</span>
      </main>
    );
  }

  if (!workspace.user) return <LoginScreen />;

  async function handleNewChat() {
    try {
      await workspace.startChat();
    } catch (error) {
      workspace.setPageError(`Could not create a chat: ${error.message}`);
    }
  }

  return (
    <div className={`app-shell ${workspace.sidebarOpen ? 'sidebar-visible' : ''}`}>
      <ChatSidebar
        chats={workspace.chats}
        activeChat={workspace.activeChat}
        user={workspace.user}
        onNewChat={handleNewChat}
        onSelectChat={workspace.loadChat}
        onLogout={workspace.signOut}
        onClose={() => workspace.setSidebarOpen(false)}
      />

      <main className="workspace">
        <ChatHeader
          title={workspace.activeChat?.title || 'New conversation'}
          onOpenSidebar={() => workspace.setSidebarOpen(true)}
        />

        <section
          className={`conversation ${workspace.messages.length ? 'has-messages' : ''}`}
          aria-live="polite"
        >
          {workspace.messages.length
            ? <MessageList messages={workspace.messages} />
            : <WelcomeScreen />}
          {workspace.pageError && (
            <div className="error-banner" role="alert">{workspace.pageError}</div>
          )}
        </section>

        <ChatComposer
          activeChat={workspace.activeChat}
          isSending={workspace.isSending}
          isUploading={workspace.isUploading}
          uploadStatus={workspace.uploadStatus}
          onSend={workspace.sendQuestion}
          onUpload={workspace.uploadPdf}
          onDismissUploadStatus={() => workspace.setUploadStatus('')}
        />
      </main>
    </div>
  );
}
