FROM jenkins/jenkins:2.580.3-lts-jdk25

# The controller is configured from casc.yaml, so skip the setup wizard.
# ALLOW_LOCAL_CHECKOUT lets it build the repository mounted at /repo. Never set it on a shared server.
ENV JAVA_OPTS="-Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true" \
    CASC_JENKINS_CONFIG=/usr/share/jenkins/casc.yaml

COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt

COPY casc.yaml /usr/share/jenkins/casc.yaml

USER root
RUN git config --system --add safe.directory '*'
