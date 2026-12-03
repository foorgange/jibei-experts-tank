package com.jb.project.utils;

import com.jb.project.domain.Project;
import com.jb.project.domain.ProjectCheckTask;
import com.jb.project.domain.ProjectTask;
import com.ruoyi.common.utils.SecurityUtils;

/**
 * 项目与任务对象级权限判断。
 */
public final class ProjectAccessUtils
{
    private ProjectAccessUtils()
    {
    }

    public static boolean canManageProject(Project project, Long userId)
    {
        return project != null && userId != null
                && (userId.equals(project.getCreateUserId()) || SecurityUtils.isAdmin(userId));
    }

    public static boolean isTaskOwnedBy(ProjectTask task, Long userId)
    {
        return task != null && userId != null && userId.equals(task.getUserId());
    }

    public static boolean isCheckTaskOwnedBy(ProjectCheckTask checkTask, Long userId)
    {
        return checkTask != null && userId != null && userId.equals(checkTask.getUserId());
    }
}
