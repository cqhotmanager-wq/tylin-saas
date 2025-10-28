package com.tylin.saas.scheduled.processor;

import org.springframework.stereotype.Component;
import tech.powerjob.worker.core.processor.ProcessResult;
import tech.powerjob.worker.core.processor.TaskContext;
import tech.powerjob.worker.core.processor.TaskResult;
import tech.powerjob.worker.core.processor.sdk.BroadcastProcessor;

import java.util.List;

@Component
public class BroadcastTaskProcessor implements BroadcastProcessor {

    @Override
    public ProcessResult process(TaskContext taskContext) throws Exception {
        return new ProcessResult(true, "release resource success");
    }

    @Override
    public ProcessResult preProcess(TaskContext context) throws Exception {
        return new ProcessResult(true, "init success");
    }

    @Override
    public ProcessResult postProcess(TaskContext context, List<TaskResult> taskResults) throws Exception {
        return new ProcessResult(true, "process success");
    }
}
