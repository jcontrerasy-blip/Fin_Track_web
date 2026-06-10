import { useQuery } from "@tanstack/react-query";
import { reportService } from "../api/report.service";

export function useMonthlySummary(year: number, month: number) {
  return useQuery({
    queryKey: ["reports", "monthly", year, month],
    queryFn: () => reportService.getMonthlySummary(year, month),
    enabled: !!year && !!month,
  });
}