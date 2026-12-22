# Reflux's RPM (RC 1 Part 8, docs/release/LINUX-PACKAGE-ARCHITECTURE.md): the Linux archive's
# contents, unchanged, in /opt/reflux, with the menu entry and icon owned by the package. Built by
# tools/packaging/linux/build-rpm.sh, which passes the version and the archive; never by hand from a modified tree.
#
# The archive carries its own Java runtime, so RPM's automatic requirements are kept for the system libraries that
# runtime links (glibc, X11, fontconfig, ALSA...), and its private libraries are neither required nor provided
# (Fedora's "Filtering Auto-Provides and Auto-Requires"). libmpv is loaded at run time by name, which no tool can see,
# so it is declared by its soname.

%global debug_package %{nil}
# The bundled runtime is installed byte for byte as it was built and tested: no stripping, no build-id links, no
# shebang mangling or bytecode compilation of anything inside it.
%global __os_install_post %{nil}
%global _build_id_links none
%global __provides_exclude_from ^/opt/reflux/.*$
# reflux_private: the basenames of the shared libraries inside the archive, given by build-rpm.sh.
%global __requires_exclude ^(%{reflux_private})\\.so.*$

Name:           reflux
Version:        %{reflux_version}
Release:        1
Summary:        Media player for your own films and shows
License:        GPL-3.0-or-later
URL:            https://reflux.rsxdevelops.dev
Source0:        %{reflux_archive}
Source1:        reflux.desktop
ExclusiveArch:  x86_64
BuildRequires:  desktop-file-utils

Requires:       libmpv.so.2()(64bit)
Requires:       libGL.so.1()(64bit)
Requires:       hicolor-icon-theme
# Optional: credentials kept across restarts (secret-tool), the folder dialog, links opened in a browser.
Recommends:     /usr/bin/secret-tool
Recommends:     /usr/bin/notify-send
Recommends:     xdg-utils
Suggests:       zenity

%description
Reflux finds the films and shows in your folders and on your servers,
identifies them, and plays them with mpv. Built for a mouse, a keyboard,
a controller and a television remote alike.

%prep
%setup -q -n reflux-%{reflux_upstream}-linux-x64

%build

%install
mkdir -p %{buildroot}/opt/reflux
cp -a bin lib %{buildroot}/opt/reflux/
rm -f %{buildroot}/opt/reflux/bin/install-desktop-entry
# Licence, notice and third-party texts beside the runtime, as in the Ubuntu package.
cp -a LICENSE.txt NOTICE.txt third-party %{buildroot}/opt/reflux/lib/
# Tells Reflux a package installed it, so it writes no menu entry of its own (LinuxDesktopEntry).
echo rpm > %{buildroot}/opt/reflux/lib/installed-by-package
desktop-file-install --dir=%{buildroot}%{_datadir}/applications %{SOURCE1}
install -D -m 0644 lib/Reflux.png %{buildroot}%{_datadir}/icons/hicolor/512x512/apps/reflux.png

%check
desktop-file-validate %{buildroot}%{_datadir}/applications/reflux.desktop
test -x %{buildroot}/opt/reflux/bin/Reflux

%files
/opt/reflux
%{_datadir}/applications/reflux.desktop
%{_datadir}/icons/hicolor/512x512/apps/reflux.png
