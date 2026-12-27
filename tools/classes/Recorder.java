import java.io.*;
import java.lang.instrument.*;
import java.security.ProtectionDomain;

/** Writes one line for each class that the game loads: loader, name, L if Mixin works on this thread (else -), parents. For tools/classes.py. */
public class Recorder {
    public static void premain(String out, Instrumentation in) throws IOException {
        PrintWriter w = new PrintWriter(new BufferedWriter(new FileWriter(out)));
        in.addTransformer(new ClassFileTransformer() {
            public byte[] transform(ClassLoader l, String name, Class<?> again, ProtectionDomain d, byte[] b) {
                if (name == null || again != null) return null;
                boolean lock = StackWalker.getInstance().walk(s -> s.skip(3).anyMatch(f -> f.getClassName().startsWith("org.spongepowered.asm.")));
                String line = (l == null ? "boot" : l.getName()) + " " + name + (lock ? " L " : " - ") + parents(b);
                synchronized (w) {
                    w.println(line.replace('/', '.'));
                    w.flush();
                }
                return null;
            }
        });
    }

    /** The parent class and the interfaces, read from the class file. */
    private static String parents(byte[] b) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(b))) {
            in.readLong();
            int n = in.readUnsignedShort();
            String[] text = new String[n];
            int[] at = new int[n];
            for (int i = 1; i < n; i++) {
                int tag = in.readUnsignedByte();
                switch (tag) {
                    case 1 -> text[i] = in.readUTF();
                    case 7 -> at[i] = in.readUnsignedShort();
                    case 8, 16, 19, 20 -> in.readUnsignedShort();
                    case 15 -> in.skipBytes(3);
                    case 5, 6 -> { in.readLong(); i++; }
                    default -> in.readInt();
                }
            }
            in.readInt();
            StringBuilder s = new StringBuilder(text[at[in.readUnsignedShort()]] + "");
            for (int i = in.readUnsignedShort(); i > 0; i--) s.append(',').append(text[at[in.readUnsignedShort()]]);
            return s.toString();
        } catch (IOException e) {
            return "?";
        }
    }
}
