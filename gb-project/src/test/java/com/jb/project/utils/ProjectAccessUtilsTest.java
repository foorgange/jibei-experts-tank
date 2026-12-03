package com.jb.project.utils;

import com.jb.project.domain.Project;
import com.jb.project.domain.ProjectCheckTask;
import com.jb.project.domain.ProjectTask;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectAccessUtilsTest
{
    @Test
    void shouldAllowOnlyCreatorOrAdministratorToManageProject()
    {
        Project project = new Project();
        project.setCreateUserId(10L);

        assertTrue(ProjectAccessUtils.canManageProject(project, 10L));
        assertFalse(ProjectAccessUtils.canManageProject(project, 11L));
        assertTrue(ProjectAccessUtils.canManageProject(project, 1L));
        assertFalse(ProjectAccessUtils.canManageProject(null, 10L));
        assertFalse(ProjectAccessUtils.canManageProject(project, null));
    }

    @Test
    void shouldAllowOnlyTaskOwnerToAccessTask()
    {
        ProjectTask task = new ProjectTask();
        task.setUserId(10L);

        assertTrue(ProjectAccessUtils.isTaskOwnedBy(task, 10L));
        assertFalse(ProjectAccessUtils.isTaskOwnedBy(task, 11L));
        assertFalse(ProjectAccessUtils.isTaskOwnedBy(null, 10L));
    }

    @Test
    void shouldAllowOnlyScoreOwnerToAccessCheckTask()
    {
        ProjectCheckTask checkTask = new ProjectCheckTask();
        checkTask.setUserId(10L);

        assertTrue(ProjectAccessUtils.isCheckTaskOwnedBy(checkTask, 10L));
        assertFalse(ProjectAccessUtils.isCheckTaskOwnedBy(checkTask, 11L));
        assertFalse(ProjectAccessUtils.isCheckTaskOwnedBy(null, 10L));
    }
}
