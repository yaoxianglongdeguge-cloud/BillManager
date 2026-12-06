package com.example.javaschoolwork.agent.trace;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.metadata.ToolMetadata;

// 重载调用方法，每次调用加入调用路径，便于后面判断模型是否真的调用了工具
public class TracingToolCallback implements ToolCallback {

    private final ToolCallback delegate;

    private final AgentTrace trace;

    public TracingToolCallback(ToolCallback delegate, AgentTrace trace) {
        this.delegate = delegate;
        this.trace = trace;
    }

    @Override
    public ToolDefinition getToolDefinition() {
        return delegate.getToolDefinition();
    }

    @Override
    public ToolMetadata getToolMetadata() {
        return delegate.getToolMetadata();
    }

    @Override
    public String call(String toolInput) {
        return call(toolInput, null);
    }

    @Override
    public String call(String toolInput, ToolContext toolContext) {

        String name = delegate.getToolDefinition().name();
        long started = System.currentTimeMillis();

        try {
            String result = (toolContext == null || toolContext.getContext().isEmpty())
                    ? delegate.call(toolInput)
                    : delegate.call(toolInput, toolContext);

            trace.add(name, toolInput, result, System.currentTimeMillis() - started);
            return result;

        } catch (RuntimeException e) {
            trace.add(name, toolInput,
                    "异常：" + e.getClass().getSimpleName() + " - " + e.getMessage(),
                    System.currentTimeMillis() - started);
            throw e;
        }
    }
}
