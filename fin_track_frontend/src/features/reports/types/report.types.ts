export type MonthlySummary = {
  year: number;
  month: number;
  totalIncome: number;
  totalExpense: number;
  balance: number;
};

export type CategorySummary = {
  categoryId: string;
  categoryName: string;
  categoryIcon?: string;
  transactionType: "INCOME" | "EXPENSE";
  total: number;
  percentage?: number;
};

export type MonthlyReportRequest = {
  year: number;
  month: number;
};