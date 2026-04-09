export type SimulationMode = "byAmount" | "byInstallment";

export interface SimulateByAmountRequest {
  numberOfInstallments: number;
  loanAmount: number;
}

export interface SimulateByInstallmentRequest {
  numberOfInstallments: number;
  targetInstallmentAmount: number;
}

export interface SimulatedLoanInstallment {
  installmentNumber: number;
  termDays: number;
  dueDate: string;
  installmentAmount: number;
  taxAmount: number;
  outstandingBalance: number;
  amortizedCapital: number;
  iofAmount: number;
  dailyIofAmount: number;
  additionalIofAmount: number;
}

export interface SimulatedLoanResponse {
  integrationReference: string;
  numberOfInstallments: number;
  loanDate: string;
  firstInstallmentDueDate: string;
  lastInstallmentDueDate: string;
  loanMonthlyTax: number;
  loanYearlyTax: number;
  fareAmount: number;
  iofAmount: number;
  loanAmount: number;
  firstInstallmentAmount: number;
  taxesAmount: number;
  disbursementAmount: number;
  financedAmount: number;
  debitAmount: number;
  effectiveMonthlyCost: number;
  effectiveYearlyCost: number;
  dailyIof: number;
  additionalIof: number;
  limitTaxableIofAmount: number | null;
  installments: SimulatedLoanInstallment[];
}

export interface ReverseSimulationResponse {
  loanAmount: number;
  targetInstallmentAmount: number;
  actualInstallmentAmount: number;
  convergenceDelta: number;
  iterations: number;
  converged: boolean;
  simulation: SimulatedLoanResponse;
}

export interface SavedSimulation {
  id: number;
  loanAmount: number;
  numberOfInstallments: number;
  firstInstallmentAmount: number;
  debitAmount: number;
  mode: SimulationMode;
}

export type BankAccountType = "checking" | "savings";
export type PixKeyType = "email" | "phone" | "cpf" | "evp";
export type BankDataType = "account" | "pix";

export interface BankAccount {
  bank: string;
  agency: string;
  accountNumber: string;
  accountDigit: string;
  accountType: BankAccountType;
}

export interface PixKey {
  keyType: PixKeyType;
  keyValue: string;
}

export interface ContractFormData {
  fullName: string;
  cpf: string;
  birthDate: string;
  email: string;
  phone: string;
  street: string;
  number: string;
  complement: string;
  neighborhood: string;
  city: string;
  state: string;
  bankDataType: BankDataType;
  bankAccount: BankAccount;
  pixKey: PixKey;
  acceptedTerms: boolean;
}

export interface ContractRequest {
  simulationReference: string;
  personalData: { fullName: string; cpf: string; birthDate: string };
  contact: { email: string; phone: string };
  address: {
    street: string;
    number: string;
    complement: string;
    neighborhood: string;
    city: string;
    state: string;
  };
  bankData: { type: BankDataType; account?: BankAccount; pix?: PixKey };
}
