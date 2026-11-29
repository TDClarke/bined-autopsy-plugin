/*
 * Copyright (C) ExBin Project, https://exbin.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.exbin.bined.jaguif.hexpat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NullMarked;
import javax.swing.JTree;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import org.exbin.auxiliary.binary_data.EditableBinaryData;
import org.exbin.jaguif.App;
import org.exbin.bined.jaguif.hexpat.gui.HexPatSidePanel;
import org.exbin.bined.jaguif.hexpat.gui.ParserTreeComponent;
import org.exbin.bined.jaguif.hexpat.service.HexPatTreeListener;
import org.exbin.bined.jaguif.hexpat.service.HexPatProcessingService;
import org.exbin.bined.jaguif.hexpat.service.hexpat.HexPattern;

/**
 * HexPat side record.
 */
@NullMarked
public class HexPatSideRecord {

    protected ParserTreeComponent parserComponent = new ParserTreeComponent();
    protected HexPatProcessingService processingService = new HexPatProcessingService();
    protected HexPatTreeListener treeListener;

    protected @Nullable DefinitionRecord definitionRecord = null;
    protected HexPatStatusType status = HexPatStatusType.NO_FILE;
    protected String processingMessage = "";

    public HexPatSideRecord() {
        JTree parserTree = parserComponent.getParserTree();
        DefaultTreeModel model = processingService.getModel();
        parserTree.setModel(model);
        BinedHexPatModule hexPatModule = App.getModule(BinedHexPatModule.class);
        treeListener = new HexPatTreeListener(parserTree, hexPatModule.getHexPatColorModifier());
        parserTree.addTreeSelectionListener(treeListener);
    }

    public void processDefinition(EditableBinaryData sourceData, HexPatSidePanel sidePanel) {
        clearParseTree();
        if (definitionRecord == null) {
            updateStatus(sidePanel, HexPatStatusType.NO_DEFINITION);
            return;
        }

        try {
            processingService.setPatternScript(new String(Files.readAllBytes(Paths.get(definitionRecord.uri)), StandardCharsets.UTF_8));
            HexPattern.Result result = processingService.parseData(sourceData);
            StringBuilder builder = new StringBuilder();
            boolean first = true;
            for (String error : result.errors) {
                if (first) {
                    first = false;
                } else {
                    builder.append("\n");
                }
                builder.append(error);
            }
            processingMessage = builder.toString();
            updateStatus(sidePanel, result.errors.isEmpty() ? HexPatStatusType.OK : HexPatStatusType.PARSE_FAILED);
        } catch (IOException ex) {
            Logger.getLogger(HexPatSideRecord.class.getName()).log(Level.SEVERE, null, ex);
            updateStatus(sidePanel, HexPatStatusType.PARSE_FAILED);
        }
    }

    public void addNodeSelectionListener(HexPatTreeListener.SelectionListener listener) {
        treeListener.addNodeSelectionListener(listener);
    }

    public void removeNodeSelectionListener(HexPatTreeListener.SelectionListener listener) {
        treeListener.removeNodeSelectionListener(listener);
    }

    @Nullable
    public Object getSelectedNode() {
        TreePath treePath = parserComponent.getParserTree().getSelectionPath();
        return treePath == null ? null : treePath.getLastPathComponent();
    }

    private void clearParseTree() {
        DefaultTreeModel model = processingService.getModel();
        model.setRoot(null);
    }

    @Nullable
    public DefinitionRecord getDefinitionRecord() {
        return definitionRecord;
    }

    public void setDefinitionRecord(DefinitionRecord definitionRecord) {
        this.definitionRecord = definitionRecord;
    }

    public ParserTreeComponent getParserComponent() {
        return parserComponent;
    }
    
    public void updateStatus(HexPatSidePanel sidePanel, HexPatStatusType status) {
        this.status = status;
        sidePanel.setStatus(status);
    }

    public HexPatStatusType getStatus() {
        return status;
    }

    public String getProcessingMessage() {
        return processingMessage;
    }
}
