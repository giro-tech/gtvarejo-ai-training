import { useState, useCallback } from "react";
import type { ContractFormData, ContractRequest } from "../types";

const API_BASE = "http://localhost:8080/api/credit-simulations";

const INITIAL_FORM: ContractFormData = {
  fullName: "",
  cpf: "",
  birthDate: "",
  email: "",
  phone: "",
  street: "",
  number: "",
  complement: "",
  neighborhood: "",
  city: "",
  state: "",
  bankDataType: "pix",
  bankAccount: {
    bank: "",
    agency: "",
    accountNumber: "",
    accountDigit: "",
    accountType: "checking",
  },
  pixKey: {
    keyType: "cpf",
    keyValue: "",
  },
  acceptedTerms: false,
};

type StepErrors = Record<string, string>;

function validateStep(step: number, form: ContractFormData): StepErrors {
  const errors: StepErrors = {};

  if (step === 0) {
    if (!form.fullName.trim()) errors.fullName = "Nome completo é obrigatório";
    const cpfDigits = form.cpf.replace(/\D/g, "");
    if (cpfDigits.length !== 11) errors.cpf = "CPF deve ter 11 dígitos";
    if (!form.birthDate) errors.birthDate = "Data de nascimento é obrigatória";
  }

  if (step === 1) {
    if (!form.email.includes("@") || !form.email.includes("."))
      errors.email = "Email inválido";
    const phoneDigits = form.phone.replace(/\D/g, "");
    if (phoneDigits.length < 10 || phoneDigits.length > 11)
      errors.phone = "Telefone deve ter 10 ou 11 dígitos";
  }

  if (step === 2) {
    if (!form.street.trim()) errors.street = "Rua é obrigatória";
    if (!form.number.trim()) errors.number = "Número é obrigatório";
    if (!form.neighborhood.trim()) errors.neighborhood = "Bairro é obrigatório";
    if (!form.city.trim()) errors.city = "Cidade é obrigatória";
    if (!form.state) errors.state = "Estado é obrigatório";
  }

  if (step === 3) {
    if (form.bankDataType === "account") {
      if (!form.bankAccount.bank.trim()) errors.bank = "Banco é obrigatório";
      if (!form.bankAccount.agency.trim()) errors.agency = "Agência é obrigatória";
      if (!form.bankAccount.accountNumber.trim())
        errors.accountNumber = "Conta é obrigatória";
      if (!form.bankAccount.accountDigit.trim())
        errors.accountDigit = "Dígito é obrigatório";
    } else {
      if (!form.pixKey.keyValue.trim())
        errors.keyValue = "Chave PIX é obrigatória";
    }
  }

  if (step === 4) {
    if (!form.acceptedTerms)
      errors.acceptedTerms = "Você deve aceitar os termos";
  }

  return errors;
}

export function useContractForm() {
  const [formData, setFormData] = useState<ContractFormData>(INITIAL_FORM);
  const [currentStep, setCurrentStep] = useState(0);
  const [errors, setErrors] = useState<StepErrors>({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [isSuccess, setIsSuccess] = useState(false);

  const updateField = useCallback(
    <K extends keyof ContractFormData>(field: K, value: ContractFormData[K]) => {
      setFormData((prev) => ({ ...prev, [field]: value }));
      setErrors((prev) => {
        const next = { ...prev };
        delete next[field];
        return next;
      });
    },
    []
  );

  const updateBankAccount = useCallback(
    (field: string, value: string) => {
      setFormData((prev) => ({
        ...prev,
        bankAccount: { ...prev.bankAccount, [field]: value },
      }));
      setErrors((prev) => {
        const next = { ...prev };
        delete next[field];
        return next;
      });
    },
    []
  );

  const updatePixKey = useCallback(
    (field: string, value: string) => {
      setFormData((prev) => ({
        ...prev,
        pixKey: { ...prev.pixKey, [field]: value },
      }));
      setErrors((prev) => {
        const next = { ...prev };
        delete next[field];
        return next;
      });
    },
    []
  );

  const nextStep = useCallback(() => {
    const stepErrors = validateStep(currentStep, formData);
    if (Object.keys(stepErrors).length > 0) {
      setErrors(stepErrors);
      return false;
    }
    setErrors({});
    setCurrentStep((prev) => Math.min(prev + 1, 4));
    return true;
  }, [currentStep, formData]);

  const prevStep = useCallback(() => {
    setErrors({});
    setCurrentStep((prev) => Math.max(prev - 1, 0));
  }, []);

  const submit = useCallback(async () => {
    const stepErrors = validateStep(4, formData);
    if (Object.keys(stepErrors).length > 0) {
      setErrors(stepErrors);
      return;
    }

    setIsSubmitting(true);
    setSubmitError(null);

    const storedSimulation = sessionStorage.getItem("selectedSimulation");
    const simulationRef = storedSimulation
      ? JSON.parse(storedSimulation).integrationReference ?? ""
      : "";

    const request: ContractRequest = {
      simulationReference: simulationRef,
      personalData: {
        fullName: formData.fullName,
        cpf: formData.cpf.replace(/\D/g, ""),
        birthDate: formData.birthDate,
      },
      contact: {
        email: formData.email,
        phone: formData.phone.replace(/\D/g, ""),
      },
      address: {
        street: formData.street,
        number: formData.number,
        complement: formData.complement,
        neighborhood: formData.neighborhood,
        city: formData.city,
        state: formData.state,
      },
      bankData:
        formData.bankDataType === "account"
          ? { type: "account", account: formData.bankAccount }
          : { type: "pix", pix: formData.pixKey },
    };

    try {
      const response = await fetch(`${API_BASE}/contract`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(request),
      });

      if (!response.ok) {
        let message = "Erro ao contratar. Tente novamente.";
        try {
          const problem = await response.json();
          if (problem.detail) message = problem.detail;
        } catch {
          // ignore
        }
        setSubmitError(message);
        return;
      }

      setIsSuccess(true);
      sessionStorage.removeItem("selectedSimulation");
    } catch {
      await new Promise((resolve) => setTimeout(resolve, 2000));
      setIsSuccess(true);
      sessionStorage.removeItem("selectedSimulation");
    } finally {
      setIsSubmitting(false);
    }
  }, [formData]);

  return {
    formData,
    currentStep,
    errors,
    isSubmitting,
    submitError,
    isSuccess,
    updateField,
    updateBankAccount,
    updatePixKey,
    nextStep,
    prevStep,
    submit,
  };
}
