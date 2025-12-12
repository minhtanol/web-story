package com.ai.chat;

public class SimpleChatOptions {
    private String model;
    private double temperature;
    private int maxTokens;

    public SimpleChatOptions() {}

    public SimpleChatOptions(String model, double temperature, int maxTokens) {
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    public String getModel() { return model; }
    public double getTemperature() { return temperature; }
    public int getMaxTokens() { return maxTokens; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String model;
        private double temperature = 0.7;
        private int maxTokens = 1000;

        public Builder model(String model) { this.model = model; return this; }
        public Builder temperature(double t) { this.temperature = t; return this; }
        public Builder maxTokens(int m) { this.maxTokens = m; return this; }
        public SimpleChatOptions build() { return new SimpleChatOptions(model, temperature, maxTokens); }
    }
}
