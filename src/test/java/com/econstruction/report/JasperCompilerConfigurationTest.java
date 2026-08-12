package com.econstruction.report;

import com.econstruction.constants.ReportConstants;
import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JRPropertiesUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JasperCompilerConfigurationTest {

    @Test
    void usesJdtCompilerFromJasperReportsProperties() throws Exception {
        String compiler = JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance())
                .getProperty(ReportConstants.JAVA_COMPILER_PROPERTY);

        assertEquals(ReportConstants.JDT_COMPILER_CLASS, compiler);
        assertNotNull(Class.forName(compiler));
        assertNotNull(Class.forName("org.eclipse.jdt.internal.compiler.Compiler"));
    }
}
