package org.develnext.jphp.core.compat;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@RunWith(Parameterized.class)
public class PhpDifferentialTest {
    private static File phpBinary;
    private static File fixturesDirectory;
    private static String jphpClasspath;

    @Parameterized.Parameters(name = "{0}")
    public static Collection<Object[]> cases() throws IOException {
        File directory = new File(requiredProperty("jphp.compat.fixturesDir"));
        List<String> lines = Files.readAllLines(
                new File(directory, "compatibility-cases.tsv").toPath(),
                StandardCharsets.UTF_8
        );

        List<Object[]> result = new ArrayList<Object[]>();
        for (String line : lines) {
            if (line.trim().isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] columns = line.split("\\t", -1);
            if (columns.length != 4) {
                throw new IllegalArgumentException("Invalid compatibility case: " + line);
            }
            result.add(new Object[]{columns[0], columns[1], columns[2], columns[3]});
        }
        return result;
    }

    @BeforeClass
    public static void verifyToolchains() throws Exception {
        phpBinary = new File(requiredProperty("php85.bin")).getCanonicalFile();
        fixturesDirectory = new File(requiredProperty("jphp.compat.fixturesDir")).getCanonicalFile();
        jphpClasspath = requiredProperty("jphp.compat.classpath");

        Assert.assertTrue("Official PHP CLI does not exist: " + phpBinary, phpBinary.isFile());
        Execution version = execute(Arrays.asList(
                phpBinary.getAbsolutePath(), "-r", "echo PHP_VERSION;"
        ));
        Assert.assertEquals("Unable to execute the PHP oracle", 0, version.exitCode);
        Assert.assertEquals(
                "Unexpected PHP oracle version",
                requiredProperty("php85.expectedVersion"),
                version.stdout
        );
    }

    private final String id;
    private final String fixturePath;
    private final String phpVersion;
    private final String layer;

    public PhpDifferentialTest(String id, String fixturePath, String phpVersion, String layer) {
        this.id = id;
        this.fixturePath = fixturePath;
        this.phpVersion = phpVersion;
        this.layer = layer;
    }

    @Test
    public void matchesOfficialPhp() throws Exception {
        File fixture = new File(fixturesDirectory, fixturePath).getCanonicalFile();
        Assert.assertTrue("Fixture does not exist: " + fixture, fixture.isFile());

        Execution php = execute(Arrays.asList(
                phpBinary.getAbsolutePath(),
                "-d", "display_errors=stderr",
                "-d", "log_errors=0",
                fixture.getAbsolutePath()
        ));

        File javaBinary = new File(
                new File(System.getProperty("java.home"), "bin"),
                isWindows() ? "java.exe" : "java"
        );
        Execution jphp = execute(Arrays.asList(
                javaBinary.getAbsolutePath(),
                "-Dfile.encoding=UTF-8",
                "-cp", jphpClasspath,
                PhpCompatibilityJphpRunner.class.getName(),
                fixture.getAbsolutePath()
        ));

        String context = id + " [PHP " + phpVersion + ", " + layer + "]";
        Assert.assertEquals(context + " exit code\nPHP stderr:\n" + php.stderr
                + "\nJPHP stderr:\n" + jphp.stderr, php.exitCode, jphp.exitCode);
        Assert.assertEquals(context + " stdout", normalize(php.stdout, fixture), normalize(jphp.stdout, fixture));
        Assert.assertEquals(context + " stderr", normalize(php.stderr, fixture), normalize(jphp.stderr, fixture));
    }

    private static String requiredProperty(String name) {
        String value = System.getProperty(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("Missing required system property: " + name);
        }
        return value;
    }

    private static String normalize(String value, File fixture) throws IOException {
        String normalized = value.replace("\r\n", "\n").replace('\r', '\n');
        String canonical = fixture.getCanonicalPath();
        normalized = normalized.replace(canonical, "<fixture>");
        normalized = normalized.replace(canonical.replace('\\', '/'), "<fixture>");
        return normalized;
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    private static Execution execute(List<String> command)
            throws IOException, InterruptedException, ExecutionException {
        Process process = new ProcessBuilder(command).start();
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<String> stdout = executor.submit(new StreamCollector(process.getInputStream()));
            Future<String> stderr = executor.submit(new StreamCollector(process.getErrorStream()));
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IOException("Compatibility process timed out: " + command.get(0));
            }
            int exitCode = process.exitValue();
            return new Execution(exitCode, stdout.get(), stderr.get());
        } finally {
            executor.shutdownNow();
        }
    }

    private static final class StreamCollector implements Callable<String> {
        private final InputStream stream;

        private StreamCollector(InputStream stream) {
            this.stream = stream;
        }

        @Override
        public String call() throws IOException {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static final class Execution {
        private final int exitCode;
        private final String stdout;
        private final String stderr;

        private Execution(int exitCode, String stdout, String stderr) {
            this.exitCode = exitCode;
            this.stdout = stdout;
            this.stderr = stderr;
        }
    }
}
