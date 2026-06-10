export type CategoryType = "INCOME" | "EXPENSE";

export type CategoryResponse = {
  id: string;
  name: string;
  type: CategoryType;
  icon?: string;
};