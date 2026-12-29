package com.polyexecute.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.polyexecute.model.SandboxMode;

@ConfigurationProperties(prefix = "polyexecute")
public class PolyExecuteProperties {

    private Execution execution = new Execution();
    private Docker docker = new Docker();
    private Tools tools = new Tools();
    private History history = new History();

    public Execution getExecution() {
        return execution;
    }

    public void setExecution(Execution execution) {
        this.execution = execution;
    }

    public Docker getDocker() {
        return docker;
    }

    public void setDocker(Docker docker) {
        this.docker = docker;
    }

    public Tools getTools() {
        return tools;
    }

    public void setTools(Tools tools) {
        this.tools = tools;
    }

    public History getHistory() {
        return history;
    }

    public void setHistory(History history) {
        this.history = history;
    }

    public static class Execution {
        private SandboxMode mode = SandboxMode.AUTO;
        private int timeoutSeconds = 8;
        private int compileTimeoutSeconds = 15;
        private int maxOutputBytes = 65536;
        private int maxCodeBytes = 102400;
        private int maxStdinBytes = 32768;
        private int memoryLimitMb = 256;
        private double cpuLimit = 1.0;
        private int pidsLimit = 64;
        private String tempRoot = System.getProperty("java.io.tmpdir") + "/polyexecute-jobs";

        public SandboxMode getMode() {
            return mode;
        }

        public void setMode(SandboxMode mode) {
            this.mode = mode;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        public int getCompileTimeoutSeconds() {
            return compileTimeoutSeconds;
        }

        public void setCompileTimeoutSeconds(int compileTimeoutSeconds) {
            this.compileTimeoutSeconds = compileTimeoutSeconds;
        }

        public int getMaxOutputBytes() {
            return maxOutputBytes;
        }

        public void setMaxOutputBytes(int maxOutputBytes) {
            this.maxOutputBytes = maxOutputBytes;
        }

        public int getMaxCodeBytes() {
            return maxCodeBytes;
        }

        public void setMaxCodeBytes(int maxCodeBytes) {
            this.maxCodeBytes = maxCodeBytes;
        }

        public int getMaxStdinBytes() {
            return maxStdinBytes;
        }

        public void setMaxStdinBytes(int maxStdinBytes) {
            this.maxStdinBytes = maxStdinBytes;
        }

        public int getMemoryLimitMb() {
            return memoryLimitMb;
        }

        public void setMemoryLimitMb(int memoryLimitMb) {
            this.memoryLimitMb = memoryLimitMb;
        }

        public double getCpuLimit() {
            return cpuLimit;
        }

        public void setCpuLimit(double cpuLimit) {
            this.cpuLimit = cpuLimit;
        }

        public int getPidsLimit() {
            return pidsLimit;
        }

        public void setPidsLimit(int pidsLimit) {
            this.pidsLimit = pidsLimit;
        }

        public String getTempRoot() {
            return tempRoot;
        }

        public void setTempRoot(String tempRoot) {
            this.tempRoot = tempRoot;
        }
    }

    public static class Docker {
        private String cImage = "gcc:13-bookworm";
        private String cppImage = "gcc:13-bookworm";
        private String javaImage = "eclipse-temurin:21-jdk-jammy";
        private String pythonImage = "python:3.12-slim";
        private String javascriptImage = "node:22-slim";

        public String getcImage() {
            return cImage;
        }

        public void setcImage(String cImage) {
            this.cImage = cImage;
        }

        public String getCppImage() {
            return cppImage;
        }

        public void setCppImage(String cppImage) {
            this.cppImage = cppImage;
        }

        public String getJavaImage() {
            return javaImage;
        }

        public void setJavaImage(String javaImage) {
            this.javaImage = javaImage;
        }

        public String getPythonImage() {
            return pythonImage;
        }

        public void setPythonImage(String pythonImage) {
            this.pythonImage = pythonImage;
        }

        public String getJavascriptImage() {
            return javascriptImage;
        }

        public void setJavascriptImage(String javascriptImage) {
            this.javascriptImage = javascriptImage;
        }
    }

    public static class Tools {
        private String gccPath;
        private String gppPath;
        private String javacPath;
        private String javaPath;
        private String pythonPath;
        private String nodePath;

        public String getGccPath() {
            return gccPath;
        }

        public void setGccPath(String gccPath) {
            this.gccPath = gccPath;
        }

        public String getGppPath() {
            return gppPath;
        }

        public void setGppPath(String gppPath) {
            this.gppPath = gppPath;
        }

        public String getJavacPath() {
            return javacPath;
        }

        public void setJavacPath(String javacPath) {
            this.javacPath = javacPath;
        }

        public String getJavaPath() {
            return javaPath;
        }

        public void setJavaPath(String javaPath) {
            this.javaPath = javaPath;
        }

        public String getPythonPath() {
            return pythonPath;
        }

        public void setPythonPath(String pythonPath) {
            this.pythonPath = pythonPath;
        }

        public String getNodePath() {
            return nodePath;
        }

        public void setNodePath(String nodePath) {
            this.nodePath = nodePath;
        }
    }

    public static class History {
        private int defaultPageSize = 25;

        public int getDefaultPageSize() {
            return defaultPageSize;
        }

        public void setDefaultPageSize(int defaultPageSize) {
            this.defaultPageSize = defaultPageSize;
        }
    }
}
