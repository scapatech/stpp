<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:wix="http://schemas.microsoft.com/wix/2006/wi">

    <!-- Copy all attributes and elements to the output. -->
    <xsl:template match="@*|*">
        <xsl:copy>
            <xsl:apply-templates select="@*" />
            <xsl:apply-templates select="*" />
        </xsl:copy>
    </xsl:template>

    <xsl:output method="xml" indent="yes" />

    <!-- Create searches for the directories to remove. -->
    <xsl:key name="cvs-search" match="wix:Directory[@Name = 'CVS']" use="@Id" />
    <xsl:key name="bin-search" match="wix:Directory[@Name = 'bin']" use="@Id" />
    <xsl:key name="java-search" match="wix:Directory[@Name = 'java']" use="@Id" />

    <!-- Remove directories. -->
    <xsl:template match="wix:Directory[@Name='CVS']" />
    <xsl:template match="wix:Directory[@Name='bin']" />
    <xsl:template match="wix:Directory[@Name='java']" />

    <!-- Remove Components referencing those directories. -->
    <xsl:template match="wix:Component[key('cvs-search', @Directory)]" />
    <xsl:template match="wix:Component[key('bin-search', @Directory)]" />
    <xsl:template match="wix:Component[key('java-search', @Directory)]" />

    <!-- Remove DirectoryRefs (and their parent Fragments) referencing those directories. -->
    <xsl:template match="wix:Fragment[wix:DirectoryRef[key('cvs-search', @Id)]]" />
    <xsl:template match="wix:Fragment[wix:DirectoryRef[key('bin-search', @Id)]]" />
    <xsl:template match="wix:Fragment[wix:DirectoryRef[key('java-search', @Id)]]" />
</xsl:stylesheet>