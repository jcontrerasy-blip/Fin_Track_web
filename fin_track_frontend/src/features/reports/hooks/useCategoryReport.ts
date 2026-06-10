import { useQuery } from "@tanstack/react-query";
import { reportService } from "../api/report.service";

export function useCategoryReport(year: number, month: number) {
  return useQuery({
    queryKey: ["reports", "by-category", year, month],
    queryFn: () => reportService.getCategoryReport(year, month),
    enabled: !!year && !!month,
  });
}