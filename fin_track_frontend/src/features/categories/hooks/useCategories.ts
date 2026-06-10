import { useQuery } from "@tanstack/react-query";
import { categoryService } from "../api/category.service";
import type { CategoryType } from "../types/category.types";

export function useCategories(type?: CategoryType) {
  const query = useQuery({
    queryKey: ["categories"],
    queryFn: categoryService.findAll,
    staleTime: Infinity,
  });

  const filtered = type
    ? query.data?.filter((c) => c.type === type)
    : query.data;

  return {
    ...query,
    data: filtered ?? [],
  };
}