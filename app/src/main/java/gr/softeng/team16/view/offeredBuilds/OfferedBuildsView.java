package gr.softeng.team16.view.offeredBuilds;

import java.util.List;

import gr.softeng.team16.domain.Build;

public interface OfferedBuildsView {
    void showSuccess(String message);
    void loadBuilds(List<Build> builds);
}
