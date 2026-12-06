export default function BrandMark({ large = false }) {
  return (
    <span className={`brand-mark${large ? ' large-mark' : ''}`} aria-hidden="true">
      P
    </span>
  );
}
