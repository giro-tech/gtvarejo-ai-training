interface StepperProps {
  currentStep: number;
  steps: string[];
}

function Stepper({ currentStep, steps }: StepperProps) {
  return (
    <div style={{ display: "flex", alignItems: "center", justifyContent: "center", marginBottom: 28 }}>
      {steps.map((label, index) => {
        const isCompleted = index < currentStep;
        const isCurrent = index === currentStep;
        const isActive = isCompleted || isCurrent;

        return (
          <div key={label} style={{ display: "flex", alignItems: "center", flex: index < steps.length - 1 ? 1 : undefined }}>
            <div style={{ display: "flex", flexDirection: "column", alignItems: "center" }}>
              <div
                style={{
                  width: 28,
                  height: 28,
                  borderRadius: "50%",
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "center",
                  backgroundColor: isActive ? "#3730a3" : "#e5e7eb",
                  color: isActive ? "#fff" : "#999",
                  fontSize: 12,
                  fontWeight: 700,
                  flexShrink: 0,
                }}
              >
                {isCompleted ? (
                  <svg width="14" height="14" viewBox="0 0 14 14" fill="none">
                    <path d="M2.5 7L5.5 10L11.5 4" stroke="#fff" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
                  </svg>
                ) : (
                  index + 1
                )}
              </div>
              <span
                style={{
                  fontSize: 10,
                  color: isActive ? "#3730a3" : "#999",
                  textAlign: "center",
                  maxWidth: 60,
                  marginTop: 4,
                }}
              >
                {label}
              </span>
            </div>
            {index < steps.length - 1 && (
              <div
                style={{
                  height: 2,
                  flex: 1,
                  margin: "0 4px",
                  backgroundColor: isCompleted ? "#3730a3" : "#e5e7eb",
                  alignSelf: "center",
                  marginBottom: 18,
                }}
              />
            )}
          </div>
        );
      })}
    </div>
  );
}

export default Stepper;
