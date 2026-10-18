import type { MonthlySummary } from "../types/summary";
import { http } from "./http";

export const summaryApi = {
  getMonthlySummary: (
    token: string,
    year: number,
    month: number,
  ): Promise<MonthlySummary> => {
    const params = new URLSearchParams();

    params.set("year", year.toString());
    params.set("month", month.toString());

    return http.get<MonthlySummary>(
      `/expenses/summary?${params.toString()}`,
      token,
    );
  },
};
