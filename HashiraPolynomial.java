import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import org.json.JSONObject;

public class HashiraPolynomial {

    // Modular inverse using Fermat's Little Theorem (since p is prime)
    private static BigInteger modInverse(BigInteger a, BigInteger p) {
        return a.modPow(p.subtract(BigInteger.TWO), p);
    }

    // Lagrange interpolation at x=0 (mod p)
    public static BigInteger lagrangeConstant(int[] x, BigInteger[] y, int k, BigInteger p) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger term = y[i];  // Start with y[i]

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger numerator = BigInteger.valueOf(-x[j]).mod(p);
                    BigInteger denominator = BigInteger.valueOf(x[i] - x[j]).mod(p);
                    BigInteger invDen = modInverse(denominator, p);

                    term = term.multiply(numerator).mod(p);
                    term = term.multiply(invDen).mod(p);
                }
            }
            result = result.add(term).mod(p);
        }

        return result.mod(p);
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage: java HashiraPolynomial <input.json>");
            return;
        }

        String content = new String(Files.readAllBytes(Paths.get(args[0])));
        JSONObject obj = new JSONObject(content);

        int n = obj.getJSONObject("keys").getInt("n");
        int k = obj.getJSONObject("keys").getInt("k");

        int[] x = new int[k];
        BigInteger[] y = new BigInteger[k];

        int count = 0;
        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;
            if (count >= k) break;

            JSONObject entry = obj.getJSONObject(key);
            int base = Integer.parseInt(entry.getString("base"));
            String valueStr = entry.getString("value");

            BigInteger yVal = new BigInteger(valueStr, base);
            x[count] = Integer.parseInt(key);
            y[count] = yVal;
            count++;
        }

        // Choose a prime modulus (must be larger than all y values)
        BigInteger p = new BigInteger("1000000007");

        BigInteger secret = lagrangeConstant(x, y, k, p);
        System.out.println(secret);
    }
}