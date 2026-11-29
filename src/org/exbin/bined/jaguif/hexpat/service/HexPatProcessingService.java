package org.exbin.bined.jaguif.hexpat.service;

import org.jspecify.annotations.NullMarked;
import javax.swing.tree.DefaultTreeModel;
import org.exbin.auxiliary.binary_data.EditableBinaryData;
import org.exbin.bined.jaguif.hexpat.service.hexpat.ByteSource;
import org.exbin.bined.jaguif.hexpat.service.hexpat.ContentByteSource;
import org.exbin.bined.jaguif.hexpat.service.hexpat.HexPattern;

/**
 * HexPat processing service.
 */
@NullMarked
public class HexPatProcessingService {

    protected Object struct;
    protected final DefaultTreeModel model = new DefaultTreeModel(null);
    protected String patternScript = "";

    public HexPatProcessingService() {
    }

    public DefaultTreeModel getModel() {
        return model;
    }

    public void setPatternScript(String patternScript) {
        this.patternScript = patternScript;
    }
    
    public HexPattern.Result parseData(EditableBinaryData sourceData) {
        ByteSource data = new ContentByteSource(sourceData);
        HexPattern.Result result = HexPattern.run(patternScript, data);
        if (result.errors.isEmpty()) {
            model.setRoot(new DataNode(result.root));
        }
        return result;
    }
}
