#include "gui/gui_eula.h"

#include "core/platform/platform.h"
#include "gui/gui_util.h"

#include <wx/filename.h>
#include <wx/stdpaths.h>
#include <wx/wx.h>

#include <cstdlib>
#include <fstream>
#include <sstream>
#include <string>

namespace lb::gui {
namespace {

// 发布包未附带 EULA.md 时的兜底摘要，保证用户仍能看到关键条款
const char* kFallbackText =
    "未能找到协议全文（EULA.md），可访问 https://lb.dxxj.de5.net 查看。\n\n"
    "关键条款摘要：\n"
    "1. 本软件按“现状”提供，不附带任何明示或默示担保。\n"
    "2. 你只能在拥有或已获明确授权的设备上使用本软件，不得用于未经同意监控他人设备。\n"
    "3. 因使用本软件导致的数据丢失、设备故障、业务中断等损失，由你自行承担；请自行备份重要数据。\n"
    "4. 传输仅限同一局域网内的已配对设备，不经过开发者服务器，软件不支持隐蔽监控用途。\n"
    "5. 源代码以 MIT 许可发布；官方安装包的使用行为受本协议约束。\n";

std::string resolve_dir(const std::string& data_dir) {
    return data_dir.empty() ? pal::data_dir() : data_dir;
}

std::string marker_path(const std::string& data_dir) {
    return pal::join_path(resolve_dir(data_dir), "eula_accepted");
}

std::string read_text(const std::string& path) {
    std::ifstream in(path, std::ios::binary);
    if (!in) return {};
    std::ostringstream ss;
    ss << in.rdbuf();
    return ss.str();
}

std::string eula_text() {
    // 优先可执行文件同目录：发布包把 EULA.md 与 exe 放在一起
    const wxString exe = wxStandardPaths::Get().GetExecutablePath();
    const wxString dir = wxFileName(exe).GetPath();
    for (const char* name : {"EULA.md", "eula.md"}) {
        const std::string path =
            U8(wxFileName(dir, wxString::FromUTF8(name)).GetFullPath());
        const std::string text = read_text(path);
        if (!text.empty()) return text;
    }
    return kFallbackText;
}

class EulaDialog : public wxDialog {
public:
    explicit EulaDialog(const wxString& body)
        : wxDialog(nullptr, wxID_ANY, W("LinkBridge 最终用户许可协议"), wxDefaultPosition,
                   wxSize(760, 620), wxDEFAULT_DIALOG_STYLE | wxRESIZE_BORDER) {
        auto* hint = new wxStaticText(
            this, wxID_ANY, W("使用 LinkBridge 前请阅读并同意以下条款。不同意将退出程序。"));
        auto* text = new wxTextCtrl(this, wxID_ANY, body, wxDefaultPosition, wxDefaultSize,
                                    wxTE_MULTILINE | wxTE_READONLY | wxTE_RICH2);
        text->SetInsertionPoint(0);

        auto* decline = new wxButton(this, wxID_ANY, W("不同意并退出"));
        auto* agree = new wxButton(this, wxID_ANY, W("同意并继续"));
        agree->SetDefault();

        auto* row = new wxBoxSizer(wxHORIZONTAL);
        row->Add(decline, 0);
        row->AddStretchSpacer();
        row->Add(agree, 0);

        auto* root = new wxBoxSizer(wxVERTICAL);
        root->Add(hint, 0, wxALL, 12);
        root->Add(text, 1, wxEXPAND | wxLEFT | wxRIGHT, 12);
        root->Add(row, 0, wxEXPAND | wxALL, 12);
        SetSizer(root);
        SetEscapeId(wxID_CANCEL);
        decline->Bind(wxEVT_BUTTON, [this](wxCommandEvent&) { EndModal(wxID_CANCEL); });
        agree->Bind(wxEVT_BUTTON, [this](wxCommandEvent&) { EndModal(wxID_OK); });
        CentreOnScreen();
    }
};

} // namespace

bool eula_accepted(const std::string& data_dir) {
    const std::string value = read_text(marker_path(data_dir));
    return !value.empty() && std::atoi(value.c_str()) >= kEulaVersion;
}

void mark_eula_accepted(const std::string& data_dir) {
    std::ofstream out(marker_path(data_dir), std::ios::binary | std::ios::trunc);
    if (out) out << kEulaVersion;
}

bool show_eula_dialog() {
    EulaDialog dialog(W(eula_text()));
    return dialog.ShowModal() == wxID_OK;
}

} // namespace lb::gui
