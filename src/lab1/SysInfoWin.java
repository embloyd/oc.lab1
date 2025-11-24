import java.io.File;

public class SysInfoWin {

    public static void main(String[] args) {
        try {
            printSystemInfo();
        } catch (Exception e) {
            System.err.println("Error getting system information: " + e.getMessage());
        }
    }

    public static void printSystemInfo() {
        //Версия ос
        String osName = System.getProperty("os.name");
        String osVersion = System.getProperty("os.version");

        //Имя компьютера и имя пользователя
        String computerName = System.getenv("COMPUTERNAME");
        String userName = System.getenv("USERNAME");

        //Архитектура процессора
        String osArch = System.getProperty("os.arch");
        String architecture = convertArchitecture(osArch);

        //Количество ядер процессора
        int availableProcessors = Runtime.getRuntime().availableProcessors();

        //Размер виртуальной и физической памяти + использование в %
        long maxMemory = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        long totalMemory = Runtime.getRuntime().totalMemory() / (1024 * 1024);
        long freeMemory = Runtime.getRuntime().freeMemory() / (1024 * 1024);
        long usedMemory = totalMemory - freeMemory;
        double memoryUsagePercent = totalMemory > 0 ? (double) usedMemory / totalMemory * 100 : 0;

        //Размер файла подкачки
        long pageFileSize = maxMemory;

        System.out.println("Windows System Information:");
        System.out.println("OS Version: " + osName + " " + osVersion);
        System.out.println("Computer Name: " + computerName);
        System.out.println("User: " + userName);
        System.out.println("Architecture: " + architecture + " (" + osArch + ")");
        System.out.println("Processors: " + availableProcessors);
        System.out.printf("Physical Memory: %dMB / %dMB (%.1f%% used)%n",
                usedMemory, totalMemory, memoryUsagePercent);
        System.out.printf("Virtual Memory: %dMB%n", maxMemory);
        System.out.printf("Page File: %dMB%n", pageFileSize);

        //Список логических дисков + их объёмы
        System.out.println("Drives:");
        File[] roots = File.listRoots();
        for (File root : roots) {
            if (root.exists() && root.canRead()) {
                long totalSpace = root.getTotalSpace() / (1024 * 1024 * 1024);
                long freeSpace = root.getFreeSpace() / (1024 * 1024 * 1024);
                long usedSpace = totalSpace - freeSpace;

                if (totalSpace > 0) {
                    double usagePercent = (double) usedSpace / totalSpace * 100;
                    System.out.printf("  - %s: %d GB free / %d GB total (%.1f%% used)%n",
                            root.getAbsolutePath(), freeSpace, totalSpace, usagePercent);
                }
            }
        }
    }

    private static String convertArchitecture(String osArch) {
        switch (osArch) {
            case "x86": return "x86 (32-bit)";
            case "amd64": return "x64 (AMD64)";
            case "aarch64": return "ARM64";
            default: return osArch;
        }
    }
}
