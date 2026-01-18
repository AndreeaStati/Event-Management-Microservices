import React from "react";

type Props = React.ButtonHTMLAttributes<HTMLButtonElement> & {
  variant?: "primary" | "ghost";
};

export default function Button({ variant = "primary", ...props }: Props) {
  return <button className={`btn ${variant}`} {...props} />;
}
