interface Props {
  etiket: string;
  aciklama?: string;
  children: React.ReactNode;
}

export default function FormAlani({ etiket, aciklama, children }: Props) {
  return (
    <label className="block">
      <div className="text-sm font-medium text-slate-200">{etiket}</div>
      {aciklama && (
        <div className="text-xs text-slate-500 mt-0.5 mb-2">{aciklama}</div>
      )}
      <div className={aciklama ? "" : "mt-2"}>{children}</div>
    </label>
  );
}
