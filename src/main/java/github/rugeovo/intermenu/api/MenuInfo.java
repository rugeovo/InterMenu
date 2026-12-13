package github.rugeovo.intermenu.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 菜单定义的只读快照，标题保留占位符。 */
public final class MenuInfo {
    private final String id;
    private final String title;
    private final List<String> layout;
    private final List<String> commands;

    public MenuInfo(String id, String title, List<String> layout, List<String> commands) {
        this.id = id;
        this.title = title;
        this.layout = Collections.unmodifiableList(new ArrayList<>(layout));
        this.commands = Collections.unmodifiableList(new ArrayList<>(commands));
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public List<String> getLayout() { return layout; }
    public List<String> getCommands() { return commands; }
}
