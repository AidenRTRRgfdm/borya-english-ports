import java.io.*;
import java.util.zip.*;
import org.objectweb.asm.*;
/** Mirrors the two MenuScreens access changes supplied by Fabric API at runtime. */
class Widen {
    static int open(int access) { return (access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC; }
    public static void main(String[] args) throws Exception {
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(args[0]))) {
            String base = "net/minecraft/client/gui/screens/MenuScreens";
            String menu = "net/minecraft/world/inventory/MenuType";
            for (int i=1; i<args.length; i++) try (ZipFile game = new ZipFile(args[i])) {
                for (String n : new String[]{base, base+"$ScreenConstructor", menu,menu+"$MenuSupplier"}) {
                    ZipEntry entry = game.getEntry(n+".class");
                    if (entry==null) continue;
                    ClassReader reader = new ClassReader(game.getInputStream(entry));
                    ClassWriter writer = new ClassWriter(0);
                    reader.accept(new ClassVisitor(Opcodes.ASM9,writer) {
                        public void visit(int v,int flags,String name,String sig,String sup,String[] itf) {
                            super.visit(v,open(flags),name,sig,sup,itf);
                        }
                        public void visitInnerClass(String name,String outer,String inner,int flags) {
                            super.visitInnerClass(name,outer,inner,(name.equals(base+"$ScreenConstructor") || name.equals(menu+"$MenuSupplier")) ? open(flags) : flags);
                        }
                        public MethodVisitor visitMethod(int flags,String name,String desc,String sig,String[] exc) {
                            return super.visitMethod((name.equals("register") || n.equals(menu) && name.equals("<init>")) ? open(flags) : flags,name,desc,sig,exc);
                        }
                    },0);
                    out.putNextEntry(new ZipEntry(entry.getName()));out.write(writer.toByteArray());out.closeEntry();
                }
            }
        }
    }
}
