import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.FileStore;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Paths;

public class SysInfoLinux {

    public static void main(String[] args) {
        try {
            printLinuxSystemInfo();
        } catch (Exception e) {
            System.err.println("Error getting system information: " + e.getMessage());
        }
    }

    public static void printLinuxSystemInfo() throws Exception {
        //Версия ядра
        String kernelVersion = System.getProperty("os.version");

        //Дистрибутив Linux
        String distroInfo = getDistroInfo();

        //Архитектура процессора
        String architecture = System.getProperty("os.arch");

        //Имя компьютера и пользователя
        String hostname = Files.readString(Paths.get("/proc/sys/kernel/hostname")).trim();
        String userName = System.getProperty("user.name");

        //Оперативная память
        MemoryInfo memoryInfo = getMemoryInfo();

        //Количество процессоров
        int processorCount = Runtime.getRuntime().availableProcessors();

        //Загрузка процессора
        String loadAverage = getLoadAverage();

        System.out.println("Linux System Information:");
        System.out.println("OS: " + distroInfo);
        System.out.println("Kernel: " + kernelVersion);
        System.out.println("Architecture: " + architecture);
        System.out.println("Hostname: " + hostname);
        System.out.println("User: " + userName);

        if (memoryInfo != null) {
            long totalMemMB = memoryInfo.memTotal / 1024;
            long freeMemMB = memoryInfo.memAvailable / 1024;
            long usedMemMB = totalMemMB - freeMemMB;
            double memoryUsage = (double) usedMemMB / totalMemMB * 100;

            System.out.printf("RAM: %dMB free / %dMB total (%.1f%% used)%n",
                    freeMemMB, totalMemMB, memoryUsage);

            long swapTotalMB = memoryInfo.swapTotal / 1024;
            long swapFreeMB = memoryInfo.swapFree / 1024;
            System.out.printf("Swap: %dMB free / %dMB total%n", swapFreeMB, swapTotalMB);
        }

        System.out.println("Processors: " + processorCount);
        System.out.println("Load average: " + loadAverage);

        //Виртуальная память
        if (memoryInfo != null && memoryInfo.vmallocTotal > 0) {
            System.out.printf("Virtual memory: %d MB%n", memoryInfo.vmallocTotal / 1024);
        }

        //Список дисков
        System.out.println("Drives:");
        printDiskInfo();
    }

    private static String getDistroInfo() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/etc/os-release"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("PRETTY_NAME=")) {
                    return line.substring(13, line.length() - 1);
                }
            }
        } catch (Exception e) {

        }
        return "Linux";
    }

    private static String getLoadAverage() {
        try {
            String loadavg = Files.readString(Paths.get("/proc/loadavg"));
            String[] parts = loadavg.split(" ");
            return parts[0] + ", " + parts[1] + ", " + parts[2];
        } catch (Exception e) {
            return "unknown";
        }
    }

    private static MemoryInfo getMemoryInfo() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/meminfo"))) {
            MemoryInfo info = new MemoryInfo();
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.startsWith("MemTotal:")) {
                    info.memTotal = extractMemoryValue(line);
                } else if (line.startsWith("MemAvailable:")) {
                    info.memAvailable = extractMemoryValue(line);
                } else if (line.startsWith("SwapTotal:")) {
                    info.swapTotal = extractMemoryValue(line);
                } else if (line.startsWith("SwapFree:")) {
                    info.swapFree = extractMemoryValue(line);
                } else if (line.startsWith("VmallocTotal:")) {
                    info.vmallocTotal = extractMemoryValue(line);
                }
            }
            return info;
        } catch (Exception e) {
            return null;
        }
    }

    private static long extractMemoryValue(String line) {
        String[] parts = line.split("\\s+");
        return Long.parseLong(parts[1]);
    }

    private static void printDiskInfo() {
        try {
            for (FileStore store : FileSystems.getDefault().getFileStores()) {
                try {
                    long totalGB = store.getTotalSpace() / (1024 * 1024 * 1024);
                    long freeGB = store.getUsableSpace() / (1024 * 1024 * 1024);
                    long usedGB = totalGB - freeGB;

                    if (totalGB > 0) {
                        System.out.printf("  %-15s %-8s %dGB free / %dGB total%n",
                                store.name(), store.type(), freeGB, totalGB);
                    }
                } catch (Exception e) {

                }
            }
        } catch (Exception e) {
            System.out.println("  Error reading disk information");
        }
    }

    static class MemoryInfo {
        long memTotal;
        long memAvailable;
        long swapTotal;
        long swapFree;
        long vmallocTotal;
    }
}
