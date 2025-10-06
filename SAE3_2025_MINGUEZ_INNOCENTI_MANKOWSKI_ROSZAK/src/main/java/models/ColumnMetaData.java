package models;

import java.sql.Types;

public class ColumnMetaData {

	private final String _name;
	private final int _jdbcType;
	private final boolean _nullable;
	private final boolean _autoIncrement;
	private final String _typeName;
	private final int _size;
	private final int _scale;
	private String _fkTable;
	private String _fkColumn;

	
	public ColumnMetaData(String name, int jdbcType, String typeName, int size,
            	int scale, boolean nullable, boolean autoIncrement) {
			this._name = name;
			this._jdbcType = jdbcType;
			this._typeName = typeName;
			this._size = size;
			this._scale = scale;
			this._nullable = nullable;
			this._autoIncrement = autoIncrement;
	}

	public String getName() {
		return _name;
	}

	public int getJdbcType() {
		return _jdbcType;
	}

	public boolean isNullable() {
		return _nullable;
	}

	public boolean isAutoIncrement() {
		return _autoIncrement;
	}

	public String getFkTable() {
		return _fkTable;
	}

	public void setFkTable(String _fkTable) {
		this._fkTable = _fkTable;
	}

	public String getFkColumn() {
		return _fkColumn;
	}

	public void setFkColumn(String _fkColumn) {
		this._fkColumn = _fkColumn;
	}

	public String getTypeName() {
		return _typeName;
	}

	public int getSize() {
		return _size;
	}

	public int getScale() {
		return _scale;
	}
	
	public boolean isForeignKey() {
        return this._fkTable != null && this._fkColumn != null;
    }

    public String placeholder() {
        String tn = (this._typeName == null ? "" : _typeName.toLowerCase());

        // NVARCHAR(MAX) / VARBINARY(MAX)
        if (this._size == -1 && (tn.contains("varchar") || tn.contains("varbinary"))) {
            return tn + "(max)";
        }

        if (this._jdbcType == Types.TIME || "time".equalsIgnoreCase(tn)) {
            int s = Math.max(0, this._scale);
            return "time(" + s + ")  HH:mm[:ss[.fraction]]";
        }

        // DECIMAL / NUMERIC
        if (this._jdbcType == Types.DECIMAL || this._jdbcType == Types.NUMERIC) {
            return tn + "(" + Math.max(1, this._size) + "," + Math.max(0, this._scale) + ")";
        }

        // CHAR / VARCHAR / NVARCHAR
        if (tn.contains("char")) {
            return tn + "(" + Math.max(1, this._size) + ")";
        }

        // FLOAT/REAL/DOUBLE
        if (this._jdbcType == Types.FLOAT || this._jdbcType == Types.REAL || this._jdbcType == Types.DOUBLE) {
            return tn;
        }

        // INT/BIGINT/SMALLINT/TINYINT/BOOLEAN
        switch (this._jdbcType) {
            case Types.INTEGER:
            case Types.BIGINT:
            case Types.SMALLINT:
            case Types.TINYINT:
            case Types.BIT:
            case Types.BOOLEAN:
            case Types.DATE:
            case Types.TIMESTAMP:
            case Types.TIMESTAMP_WITH_TIMEZONE:
                return tn;
            default:
                if (this._size > 0) {
                    return tn + "(" + this._size + (this._scale > 0 ? ("," + this._scale) : "") + ")";
                }
                return tn;
        }
    }

}
