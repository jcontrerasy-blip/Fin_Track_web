import { api } from "@/lib/axios";
import type { CategorySummary, MonthlySummary } from "../types/report.types";

export const reportService = {
  getMonthlySummary: async (
    year: number,
    month: number
  ): Promise<MonthlySummary> => {
    const { data } = await api.get<MonthlySummary>("/reports/monthly", {
      params: { year, month },
    });
    return data;
  },

  getCategoryReport: async (
    year: number,
    month: number
  ): Promise<CategorySummary[]> => {
    const { data } = await api.get<CategorySummary[]>(
      "/reports/by-category",
      { params: { year, month } }
    );
    return data;
  },
};