#pragma once
// 首次启动的 EULA 同意流程：同意状态持久化 + 协议全文展示。
#include <string>

namespace lb::gui {

constexpr int kEulaVersion = 1;

// 是否已接受当前版本的协议；data_dir 为空时使用默认数据目录
bool eula_accepted(const std::string& data_dir);

// 记录为已接受
void mark_eula_accepted(const std::string& data_dir);

// 模态展示协议并等待选择；返回 true 表示同意
bool show_eula_dialog();

} // namespace lb::gui
