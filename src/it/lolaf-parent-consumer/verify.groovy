import java.util.jar.JarFile

def target = new File(basedir, 'library/target')
def log = new File(basedir, 'build.log').text

new JarFile(new File(target, 'library-0.1.0-SNAPSHOT.jar')).withCloseable { jar ->
    def manifest = jar.manifest.mainAttributes
    assert manifest.getValue('Automatic-Module-Name') == 'org.lolaf.it.library'
    assert manifest.getValue('Implementation-URL') == 'https://github.com/lolaf-org/library'
    assert manifest.getValue('Implementation-Vendor') == 'Lolaf.org'
    assert manifest.getValue('Implementation-Version') == '0.1.0-SNAPSHOT'
    assert manifest.getValue('Built-By') == 'Lolaf'
    assert jar.getEntry('META-INF/LICENSE.txt') != null
    assert jar.getEntry('org/lolaf/it/library/Greeter.class') != null
}

new JarFile(new File(target, 'library-0.1.0-SNAPSHOT-sources.jar')).withCloseable { sources ->
    assert sources.getEntry('org/lolaf/it/library/Greeting.java') != null
}

new JarFile(new File(target, 'library-0.1.0-SNAPSHOT-javadoc.jar')).withCloseable { javadoc ->
    def page = javadoc.getEntry('org/lolaf/it/library/Greeting.html')
    assert page != null
    def html = javadoc.getInputStream(page).text
    assert html.contains('getRecipient') : 'javadoc must read the delomboked sources'
    assert html.contains('Copyright &#169; 2024&#x2013;2026 <a href="https://www.lolaf.org">Lolaf.org</a>')
}

assert log.contains('Tests run: 2, Failures: 0, Errors: 0, Skipped: 0')
assert !log.contains('self-attaching') : 'Mockito must be loaded as an agent'
assert log =~ /license:.*:check \(check-license-headers\) @ library-parent/
assert !(log =~ /license:.*:check \(check-license-headers\) @ library ---/) : 'the license check runs from the root alone'
assert log =~ /gpg:.*:sign \(sign-artifacts\) @ library ---/ : 'the release profile of the parent must activate'
assert !(log =~ /lombok:.*:delombok .* @ library-parent/) : 'delombok must be unbound where there are no main sources'

def effectivePom = new groovy.xml.XmlSlurper().parse(new File(basedir, 'target/effective-pom.xml'))
def centralPublishing = effectivePom.build.plugins.plugin.find { it.artifactId == 'central-publishing-maven-plugin' }
assert centralPublishing.configuration.autoPublish == 'false' : 'the release profile of the parent configures the upload'
assert centralPublishing.configuration.excludeArtifacts.excludeArtifact*.text() == ['library-kept-off-central'] :
        'and the project adds what it keeps off Central'
assert centralPublishing.version == '0.12.0'

assert effectivePom.build.plugins.plugin.find { it.artifactId == 'maven-invoker-plugin' }.isEmpty() :
        'what the parent uses to test itself must not reach a project'

def release = effectivePom.build.pluginManagement.plugins.plugin.find { it.artifactId == 'maven-release-plugin' }
assert release.configuration.arguments.text().trim() == '-T1C'

return true
