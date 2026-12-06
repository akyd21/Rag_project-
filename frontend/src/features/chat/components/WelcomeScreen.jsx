export default function WelcomeScreen() {
  return (
    <div className="welcome">
      <div className="welcome-icon">
        <span className="welcome-sparkle">✳</span>
        <span className="welcome-paper">▤</span>
      </div>
      <p className="eyebrow">A LITTLE MORE CLARITY</p>
      <h1>Make your PDFs<br /><span>make sense.</span></h1>
      <p className="welcome-copy">
        Drop in a document and ask anything. Pagewise finds the details
        and brings you answers you can trace back to the source.
      </p>
      <div className="welcome-steps">
        <div><span className="step-number">01</span><span>Choose a PDF</span></div>
        <span className="step-arrow" aria-hidden="true">→</span>
        <div><span className="step-number">02</span><span>Ask away</span></div>
        <span className="step-arrow" aria-hidden="true">→</span>
        <div><span className="step-number">03</span><span>Get the details</span></div>
      </div>
    </div>
  );
}
