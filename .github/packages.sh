#!/usr/bin/env bash
# Installs the Ubuntu packages named, for the build's jobs, and gives up a mirror that crawls. In run 2309 the runners' mirror handed one
# job ffmpeg so slowly that the job waited 37 minutes for it, nine times as long as everything else it does.
#
#   .github/packages.sh ffmpeg xvfb ...
#
# The files are fetched apart from being installed: a fetch that is cut off leaves nothing half done, and the next one goes on from it.
set -u
quiet=(-qq -y -o DPkg::Lock::Timeout=120)
fetch=("${quiet[@]}" -o Acquire::Retries=2 -o Acquire::http::Timeout=20 -o Acquire::https::Timeout=20)
for attempt in 1 2 3 4; do
  if sudo timeout --kill-after=10 90 apt-get "${fetch[@]}" update &&
     sudo timeout --kill-after=10 180 apt-get "${fetch[@]}" install --download-only "$@"; then
    exec sudo apt-get "${quiet[@]}" install "$@"
  fi
  echo "The packages did not come in time (attempt $attempt): $*"
  # The mirror nearest the runners is asked first. Once it has failed, Ubuntu's own is asked in its place.
  for list in /etc/apt/apt-mirrors.txt /etc/apt/sources.list /etc/apt/sources.list.d/*.sources; do
    if [ -f "$list" ]; then
      sudo sed -i 's#https\?://azure\.archive\.ubuntu\.com/ubuntu/\?#http://archive.ubuntu.com/ubuntu/#g' "$list"
    fi
  done
done
exit 1
