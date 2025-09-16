import java.io.BufferedReader;
import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;

public class ques{
    public static void main(String[] args) {
        try {
            // 🔹 Read JSON from local file
            BufferedReader br = new BufferedReader(new FileReader("test2.json"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();

            JSONObject obj = new JSONObject(sb.toString());
            JSONObject keys = obj.getJSONObject("keys");
            int n = keys.getInt("n");
            int k = keys.getInt("k");
            int m = k - 1; // degree of polynomial

            // Collect points
            List<double[]> points = new ArrayList<>();
            for (String key : obj.keySet()) {
                if (key.equals("keys")) continue;
                int x = Integer.parseInt(key);
                JSONObject valObj = obj.getJSONObject(key);
                int base = Integer.parseInt(valObj.getString("base"));
                String value = valObj.getString("value");
                BigInteger yBig = new BigInteger(value, base);
                double y = yBig.doubleValue();
                points.add(new double[]{x, y});
            }

            // Use first k points
            double[][] A = new double[k][k];
            double[] B = new double[k];
            for (int i = 0; i < k; i++) {
                double x = points.get(i)[0];
                double y = points.get(i)[1];
                for (int j = 0; j < k; j++) {
                    A[i][j] = Math.pow(x, j);
                }
                B[i] = y;
            }

            double[] coeffs = gaussianElimination(A, B);

            System.out.println("✅ Constant term c = " + coeffs[0]);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Gaussian elimination solver
    private static double[] gaussianElimination(double[][] A, double[] B) {
        int n = B.length;
        for (int i = 0; i < n; i++) {
            int max = i;
            for (int j = i + 1; j < n; j++) {
                if (Math.abs(A[j][i]) > Math.abs(A[max][i])) max = j;
            }
            double[] temp = A[i]; A[i] = A[max]; A[max] = temp;
            double t = B[i]; B[i] = B[max]; B[max] = t;

            for (int j = i + 1; j < n; j++) {
                double factor = A[j][i] / A[i][i];
                B[j] -= factor * B[i];
                for (int k = i; k < n; k++) {
                    A[j][k] -= factor * A[i][k];
                }
            }
        }

        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double sum = 0.0;
            for (int j = i + 1; j < n; j++) {
                sum += A[i][j] * x[j];
            }
            x[i] = (B[i] - sum) / A[i][i];
        }
        return x;
    }
}
