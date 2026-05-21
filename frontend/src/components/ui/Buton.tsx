interface Props {
  children: React.ReactNode;
  type?: "button" | "submit" | "reset";
  onClick?: () => void;
}

export default function Buton({ children, type = "button", onClick }: Props) {
  return (
    <button
      type={type}
      onClick={onClick}
      className="w-full py-3 rounded-xl font-semibold text-white bg-gradient-to-r from-sky-500 to-blue-600 hover:from-sky-400 hover:to-blue-500 shadow-lg shadow-blue-900/40 transition-all active:scale-[0.99]"
    >
      {children}
    </button>
  );
}
