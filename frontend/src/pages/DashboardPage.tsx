import {
  Alert,
  Center,
  Loader,
  Paper,
  SimpleGrid,
  Stack,
  Text,
  Title,
} from "@mantine/core";
import { useEffect, useState } from "react";
import { summaryApi } from "../api/summary";
import { useAuth } from "../auth/AuthContext";
import { formatCurrency } from "../constants/expenseFormatters";
import type { MonthlySummary } from "../types/summary";

function DashboardPage() {
  const now = new Date();
  const { token } = useAuth();

  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [summary, setSummary] = useState<MonthlySummary | null>(null);

  useEffect(() => {
    if (!token) return;

    let ignore = false;

    async function loadSummary(authToken: string) {
      setLoading(true);
      setError(null);
      setSummary(null);

      try {
        const response = await summaryApi.getMonthlySummary(
          authToken,
          year,
          month,
        );

        if (!ignore) {
          setSummary(response);
        }
      } catch (err) {
        if (!ignore) {
          console.error(err);
          setError("Não foi possível carregar o resumo mensal.");
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    }

    loadSummary(token);

    return () => {
      ignore = true;
    };
  }, [token, year, month]);

  return (
    <Stack gap="lg">
      <Title order={1}>Dashboard</Title>

      {loading ? (
        <Center py="xl">
          <Loader />
        </Center>
      ) : error ? (
        <Alert color="red" title="Erro">
          {error}
        </Alert>
      ) : summary ? (
        <SimpleGrid cols={{ base: 1, sm: 3 }}>
          {
            <Paper withBorder p="lg" radius="md">
              <Text c="dimmed" size="sm">
                Total de despesas
              </Text>

              <Text fw={700} size="xl">
                {formatCurrency(summary.totalAmount)}
              </Text>
            </Paper>
          }
          {
            <Paper withBorder p="lg" radius="md">
              <Text c="dimmed" size="sm">
                Total de despesas
              </Text>

              <Text fw={700} size="xl">
                {formatCurrency(summary.paidAmount)}
              </Text>
            </Paper>
          }
          {
            <Paper withBorder p="lg" radius="md">
              <Text c="dimmed" size="sm">
                Total de despesas
              </Text>

              <Text fw={700} size="xl">
                {formatCurrency(summary.pendingAmount)}
              </Text>
            </Paper>
          }
        </SimpleGrid>
      ) : null}
    </Stack>
  );
}

export default DashboardPage;
