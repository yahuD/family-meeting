/**
 * 家晤小程序 — 主题切换脚本
 * 
 * 用法：
 *   node src/styles/switch-theme.js          # 查看当前主题
 *   node src/styles/switch-theme.js a        # 切换到方案A：年轻家长版
 *   node src/styles/switch-theme.js b        # 切换到方案B：专业信赖版
 */

const fs = require('fs');
const path = require('path');

const stylesDir = path.resolve(__dirname);
const globalScss = path.join(stylesDir, 'global.scss');
const themeA = path.join(stylesDir, 'theme-a-young-parent.scss');
const themeB = path.join(stylesDir, 'theme-b-professional.scss');

function getCurrentTheme() {
  const content = fs.readFileSync(globalScss, 'utf8');
  if (content.includes('专业信赖风') || content.includes('Professional Trust')) {
    return '方案B：专业信赖版';
  }
  return '方案A：年轻家长版';
}

function switchTheme(target) {
  let source;
  let name;
  
  if (target === 'a') {
    source = themeA;
    name = '方案A：年轻家长版';
  } else if (target === 'b') {
    source = themeB;
    name = '方案B：专业信赖版';
  } else {
    console.log('用法: node switch-theme.js [a|b]');
    console.log('  a - 方案A：年轻家长版（活泼童趣）');
    console.log('  b - 方案B：专业信赖版（沉稳专业）');
    process.exit(1);
  }

  if (!fs.existsSync(source)) {
    console.error(`主题文件不存在: ${source}`);
    process.exit(1);
  }

  const content = fs.readFileSync(source, 'utf8');
  fs.writeFileSync(globalScss, content, 'utf8');
  console.log(`已切换到 ${name}`);
  console.log(`请重新编译小程序查看效果`);
}

const command = process.argv[2];

if (!command) {
  console.log(`当前主题: ${getCurrentTheme()}`);
  console.log('切换命令:');
  console.log('  node switch-theme.js a  - 切换到方案A：年轻家长版');
  console.log('  node switch-theme.js b  - 切换到方案B：专业信赖版');
} else {
  switchTheme(command);
}
