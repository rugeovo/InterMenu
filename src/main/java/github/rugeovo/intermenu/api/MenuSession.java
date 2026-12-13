package github.rugeovo.intermenu.api;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 单次窗口的句柄。关闭、切换或重载后，写操作返回 false，读取变量返回空。
 * 同一玩家下一次打开同名菜单也会获得新的句柄。
 */
public interface MenuSession {
    UUID getPlayerId();
    String getMenuId();
    boolean isActive();

    /** 只读浅拷贝。 */
    Map<String, Object> getVariables();
    Optional<Object> getVariable(String key);

    /** null 删除变量，修改后可按需调用 refresh 或 update。 */
    boolean setVariable(String key, Object value);

    /** 重新判断子图标条件并绘制。 */
    boolean refresh();
    boolean refresh(int slot);
    boolean refresh(char icon);

    /** 保留当前子图标选择，重新绘制。 */
    boolean update();
    boolean update(int slot);
    boolean update(char icon);

    /** 只关闭该句柄对应的窗口。 */
    boolean close();
}
