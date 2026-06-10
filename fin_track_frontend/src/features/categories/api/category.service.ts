import { api } from "@/lib/axios";
import type { CategoryResponse } from "../types/category.types";

export const categoryService = {
  findAll: async (): Promise<CategoryResponse[]> => {
    const { data } = await api.get<CategoryResponse[]>("/categories");
    return data;
  },
};