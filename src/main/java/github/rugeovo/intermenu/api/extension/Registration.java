package github.rugeovo.intermenu.api.extension;

/** 主线程上可重复关闭。所属插件停用时 InterMenu 自动注销。 */
public interface Registration extends AutoCloseable {
    String getKey();

    @Override
    void close();
}
