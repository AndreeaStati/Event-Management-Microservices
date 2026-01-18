import Button from "./Button";

export default function Tabs({
  value,
  onChange,
}: {
  value: "events" | "packets";
  onChange: (v: "events" | "packets") => void;
}) {
  return (
    <div className="tabs">
      <Button
        variant={value === "events" ? "primary" : "ghost"}
        onClick={() => onChange("events")}
      >
        Events
      </Button>
      <Button
        variant={value === "packets" ? "primary" : "ghost"}
        onClick={() => onChange("packets")}
      >
        Packets
      </Button>
    </div>
  );
}
