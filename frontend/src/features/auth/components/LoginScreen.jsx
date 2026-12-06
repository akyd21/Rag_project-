import BrandMark from '../../../components/BrandMark.jsx';

export default function LoginScreen() {
  return (
    <main className="login-page">
      <section className="login-card">
        <BrandMark large />
        <p className="eyebrow">YOUR PERSONAL READING SPACE</p>
        <h1>Answers live in your documents.</h1>
        <p className="login-copy">
          Upload a PDF, ask a question, and get a clear answer grounded in the
          pages that matter.
        </p>
        <a className="google-button" href="/oauth2/authorization/google">
          <span className="google-g" aria-hidden="true">G</span>
          Continue with Google
          <span aria-hidden="true">↗</span>
        </a>
        <p className="login-footnote">Your chats and documents stay private to your account.</p>
      </section>
      <div className="login-decoration decoration-one" />
      <div className="login-decoration decoration-two" />
    </main>
  );
}
