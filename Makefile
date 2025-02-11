# 当前 HEAD 的 tag
HEAD_TAG = $(shell git describe --exact-match --tags 2>/dev/null)

# 当前分支名
HEAD_BRANCH = $(shell git rev-parse --abbrev-ref HEAD)

# 当前 commit hash
HEAD_HASH = $(shell git rev-parse HEAD)

# 1. 如果HEAD存在tag，则GIT_VERSION=<版本名称>-<企业版/社区版> <commit>
# PS: 通常会在版本名称前增加字符“v”作为tag内容，当版本名称为 3.2411.0时，tag内容为v3.2411.0 
# e.g. tag为v3.2411.0时，GIT_VERSION=3.2411.0 a6355ff4cf8d181315a2b30341bc954b29576b11
# 2. 如果HEAD没有tag，则GIT_VERSION=<分支名> <commit>
# e.g. 分支名为main时，GIT_VERSION=main a6355ff4cf8d181315a2b30341bc954b29576b11
# e.g. 分支名为release-3.2411.x时，GIT_VERSION=release-3.2411.x a6355ff4cf8d181315a2b30341bc954b29576b11
override GIT_VERSION = $(if $(HEAD_TAG),$(shell echo $(HEAD_TAG) | sed 's/^v//'),$(HEAD_BRANCH))${CUSTOM} $(HEAD_HASH)
override DOCKER         		= $(shell which docker)
override PLUGIN_NAME 			= sqle-db2-plugin.jar

JAR_NAME = db2plugin-0.0.1-SNAPSHOT.jar
TARGET_DIR = ./target
PROJECT_VERSION = $(shell if [ "$$(git tag --points-at HEAD | tail -n1)" ]; then git tag --points-at HEAD | tail -n1 | sed 's/v\(.*\)/\1/'; else git rev-parse --abbrev-ref HEAD | sed 's/release-\(.*\)/\1/' | tr '-' '\n' | head -n1; fi)

default: docker_install

upload:
	curl -T $(TARGET_DIR)/$(JAR_NAME) ftp://$(RELEASE_FTPD_HOST)/actiontech-sqle/plugins/$(PROJECT_VERSION)/$(PLUGIN_NAME) --ftp-create-dirs

docker_install:
	docker run --rm -v $(shell pwd):/sqle-plugin -v /tmp/mvn_tmp/repository:/root/.m2/repository reg.actiontech.com/actiontech-dev/maven:3.8-openjdk-8-slim sh -c "cd /sqle-plugin && mvn install -Dapp.version=\"$(GIT_VERSION)\""
	